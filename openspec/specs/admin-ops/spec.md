# 运维接口

## Overview

运维接口用于处理系统无法自动流转的边缘场景。所有运维操作必须写入 `recon_audit_log`。当前阶段预留空实现，接口定义和校验逻辑完整实现。

## 公共约束

- Controller 路径前缀：`/api/admin/recon`
- 所有接口要求 `operator`（操作人）和 `reason`（操作原因）字段，不可为空
- 所有接口统一返回 `ApiResult<Void>`
- 当前阶段不做接口认证（认证在 Gateway 层）

## 接口1：手工核销

```
POST /api/admin/recon/manual-writeOff
```

**请求体**：

```java
@Data
public class ManualWriteOffRequest {
    @NotBlank
    private String reconNo;         // 对账编号

    @NotBlank
    private String confirmBatchId;  // 确认批次号

    @NotBlank
    private String operator;        // 操作人

    @NotBlank
    private String reason;          // 操作原因
}
```

**处理流程**：

```
GIVEN 收到手工核销请求
WHEN  系统处理
THEN
  1. 查询 recon_task by reconNo，校验存在
  2. 查询 recon_confirm by confirmBatchId，校验存在且 confirm_status=1
  3. 更新该 confirmBatchId 下所有 confirm_detail (confirm_status=1) 的 writeOff_status = 1
  4. 调用 WriteOffExecutor.execute(reconNo, confirmBatchId)
  5. 写入 audit_log (action=MANUAL_WRITE_OFF)
  6. 检查 task 下所有 confirm 是否全部核销完成
     IF 全部完成 → updateTaskState(reconNo, manual_closed)
  7. 返回 ApiResult.success(null)
```

**错误场景**：
- reconNo 不存在 → 返回 `ApiResult.fail("1003", "对账编号不存在")`
- confirmBatchId 不存在 → 返回 `ApiResult.fail("1003", "确认批次不存在")`

## 接口2：线下打款补录

```
POST /api/admin/recon/offline-payment
```

**请求体**：

```java
@Data
public class OfflinePaymentRequest {
    @NotBlank
    private String reconNo;            // 对账编号

    @NotNull
    private LocalDateTime payTime;     // 支付时间

    @NotNull
    private BigDecimal payAmount;      // 支付金额（可为 0）

    @NotBlank
    private String payFlowId;          // 银行流水（线下可填手工编号）

    @NotEmpty
    private List<String> confirmBatchIds; // 关联确认批次

    @NotBlank
    private String operator;

    @NotBlank
    private String reason;
}
```

**处理流程**：

```
GIVEN 收到线下打款补录请求
WHEN  系统处理
THEN
  1. 查询 recon_task by reconNo，校验存在
  2. 写入 recon_payment (source="offline", verify_status=1)
     payer/payee 信息可填默认值 "线下打款"
  3. 更新关联 confirm_detail.payment_status = 1
  4. updateTaskState(reconNo, writeOff)
  5. 写入 audit_log (action=OFFLINE_PAYMENT)
  6. 返回 ApiResult.success(null)
```

## 接口3：跳过支付

```
POST /api/admin/recon/skip-payment
```

**请求体**：

```java
@Data
public class SkipPaymentRequest {
    @NotEmpty
    private List<String> reconNos;     // 对账编号列表（支持批量）

    @NotBlank
    private String operator;

    @NotBlank
    private String reason;
}
```

**处理流程**：

```
GIVEN 收到跳过支付请求
WHEN  系统处理
THEN
  FOR EACH reconNo IN reconNos:
    1. 查询 recon_task，校验 recon_state IN (payment_pending, confirm)
    2. updateTaskState(reconNo, writeOff)
    3. 写入 audit_log (action=SKIP_PAYMENT)
  返回 ApiResult.success(null)
```

**错误场景**：
- task 状态不是 payment_pending 或 confirm → `ApiResult.fail("1005", "状态不允许当前操作")`

## 接口4：状态修正

```
POST /api/admin/recon/fix-state
```

**请求体**：

```java
@Data
public class FixStateRequest {
    @NotBlank
    private String reconNo;

    @NotBlank
    @Pattern(regexp = "submit|confirm|payment|payment_pending|writeOff|completed|manual_closed")
    private String targetState;        // 目标状态

    @NotBlank
    private String operator;

    @NotBlank
    private String reason;
}
```

**处理流程**：

```
GIVEN 收到状态修正请求
WHEN  系统处理
THEN
  1. 查询 recon_task by reconNo
  2. 记录 beforeState = task.recon_state
  3. 直接更新 task.recon_state = targetState（跳过合法性校验）
  4. 写入 audit_log (action=STATE_CHANGE, beforeState, afterState, remark 含 "MANUAL_FIX")
  5. 返回 ApiResult.success(null)
```

> 注意：fix-state 是特权接口，跳过状态机合法性校验，仅在紧急情况下使用。

## 接口5：重新解析

```
POST /api/admin/recon/reparse
```

**请求体**：

```java
@Data
public class ReparseRequest {
    @NotBlank
    private String reconNo;

    @NotBlank
    private String batchId;            // 需要重新解析的 submit 批次号

    @NotBlank
    private String operator;

    @NotBlank
    private String reason;
}
```

**处理流程**：

```
GIVEN 收到重新解析请求
WHEN  系统处理
THEN
  1. 查询 recon_submit by batchId，校验存在且 submit_status = 2（解析失败）
  2. 删除该 batchId 下所有 recon_submit_detail (物理删除或 is_deleted=1)
  3. 重新从 SFTP 下载文件（使用 submit.file_url）
  4. 调用 ReconFileParser 重新解析
  5. 写入新的 recon_submit_detail
  6. 更新 submit_status = 1 或 2
  7. 写入 audit_log (action=REPARSE)
  8. 返回 ApiResult.success(null)
```

**错误场景**：
- submit_status != 2 → `ApiResult.fail("1005", "仅解析失败的批次支持重新解析")`

## 接口6：任务重跑（后续迭代）

```
POST /api/admin/recon/rerun
```

当前阶段不实现，仅保留接口定义。调用时返回 `ApiResult.fail("9999", "功能暂未实现")`。
