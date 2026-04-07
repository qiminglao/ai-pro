# 渠道适配层

## Overview

保司对外提供 3 个 HTTP 接口供保代调用。每个渠道的报文格式不同，通过适配层转换为保司内部通用模型。

## 架构（数据流）

```
保代请求 → 渠道 Controller（每渠道独立，强类型 DTO + @Valid）
                → ChannelRequestAdapter.adaptXxx()
                    → 通用内部 DTO
                        → ReconProcessorRegistry.getProcessor(chlCode)
                            → AbstractReconProcessor.handleXxx()
                                → 返回 ApiResult<T>
```

## 统一响应格式

所有接口统一返回 `ApiResult<T>`：

```java
@Data
public class ApiResult<T> {
    private String code;    // "0000"=成功, 其他=失败
    private String message; // 提示信息
    private T data;         // 响应数据（可为 null）

    public static <T> ApiResult<T> success(T data) { ... }
    public static <T> ApiResult<T> fail(String code, String message) { ... }
}
```

### 错误码

| code | 含义 |
|------|------|
| `0000` | 成功 |
| `1001` | 参数校验失败 |
| `1002` | 渠道编码不存在 |
| `1003` | 对账编号不存在 |
| `1004` | 对账编号已存在（重复提交） |
| `1005` | 状态不允许当前操作 |
| `1006` | 文件解析失败 |
| `1007` | 支付校验不通过 |
| `9999` | 系统内部错误 |

## 接口1：文件通知

**用途**：保代上传文件到 SFTP 后，调用此接口通知保司。

**内部通用模型 — ReconFileNotifyDTO**：

```java
@Data
public class ReconFileNotifyDTO {
    @NotBlank
    private String chlCode;             // 渠道编码

    @NotBlank
    @Pattern(regexp = "submit|confirm")
    private String notifyType;          // submit=提交通知, confirm=确认通知

    @NotBlank
    @Pattern(regexp = "premium|surrender|netting|claim")
    private String reconScene;          // 对账场景

    @NotBlank
    @Pattern(regexp = "\\d{8}")
    private String reconDate;           // 对账日期 yyyyMMdd

    @NotNull
    private LocalDateTime reconStartTm; // 账期开始(含)

    @NotNull
    private LocalDateTime reconEndTm;   // 账期结束(不含)

    private String reconNo;             // 保代发起时由保代传入，保司发起时为 null

    @NotEmpty
    private List<FileItem> files;       // 文件列表

    @Data
    public static class FileItem {
        @NotBlank
        private String fileName;        // 文件名（如 tc_policy_20260309.csv）

        @NotBlank
        private String filePath;        // SFTP 路径（如 /write/tc_policy_20260309.csv）

        @NotBlank
        @Pattern(regexp = "submit|match|dismatch")
        private String fileType;        // 文件类型

        @NotNull
        private Integer recordCount;    // 记录数
    }
}
```

**处理流程**：

```
GIVEN 收到 ReconFileNotifyDTO
WHEN  notifyType = "submit"（保代发起模式的账单提交）
THEN
  1. 通过 Registry 获取 Processor
  2. 创建 recon_task (recon_no 取自 dto.reconNo)
  3. 从 SFTP 下载文件
  4. 调用 ReconFileParser 解析，写入 recon_submit + detail
  5. 触发对账逻辑
  6. 返回 ApiResult.success(reconNo)

WHEN  notifyType = "confirm"（保司发起模式的保代确认）
THEN
  1. 通过 dto.reconDate + chlCode 查询已有的 recon_task
  2. 从 SFTP 下载确认文件
  3. 解析确认文件，写入 recon_confirm + detail
  4. 计算金额汇总 (premium_in/premium_out/premium)
  5. 根据 recon_scene 判断下一步状态
  6. 返回 ApiResult.success(null)
```

## 接口2：打款通知

**用途**：保代完成银行打款后通知保司。

**内部通用模型 — ReconPaymentNotifyDTO**：

```java
@Data
public class ReconPaymentNotifyDTO {
    @NotBlank
    private String chlCode;             // 渠道编码

    @NotNull
    private LocalDateTime payTime;      // 支付时间

    @NotBlank
    private String payFlowId;           // 银行交易流水号

    private String chnlPayNo;          // 渠道内部支付批次号（可选）

    @NotNull
    private BigDecimal payAmount;       // 支付金额

    @NotBlank
    private String payerName;           // 付款方户名

    @NotBlank
    private String payerAccount;        // 付款方账号

    @NotBlank
    private String payerBank;           // 付款方银行

    @NotBlank
    private String payeeName;           // 收款方户名

    @NotBlank
    private String payeeAccount;        // 收款方账号

    @NotBlank
    private String payeeBank;           // 收款方银行

    @NotEmpty
    private List<String> confirmBatchIds;  // 确认批次号列表（适配器转换后）
}
```

**处理流程**：

```
GIVEN 收到 ReconPaymentNotifyDTO
WHEN  系统处理打款通知
THEN
  1. 根据 confirmBatchIds 查询所有关联的 recon_confirm
  2. 执行 L1 校验：pay_amount == SUM(confirm.premium WHERE confirm_status=1)
  3. 执行 L2 校验：SUM(premium_in) - SUM(premium_out) == pay_amount
  4. 写入 recon_payment 表
  5. IF verify_status=1:
     a. 更新关联 confirm_detail.payment_status = 1
     b. 更新关联 task.recon_state → "payment"
  6. IF verify_status=0:
     a. 触发 AlertNotifier
     b. task 状态不变
  7. 返回 ApiResult.success(verifyStatus)
```

## 接口3：状态查询

**用途**：保代查询保司对账文件上传状态。

**内部通用模型 — ReconStatusQueryDTO**：

```java
@Data
public class ReconStatusQueryDTO {
    @NotBlank
    private String chlCode;             // 渠道编码

    @NotBlank
    @Pattern(regexp = "\\d{8}")
    private String reconDate;           // 对账日期 yyyyMMdd

    @NotBlank
    @Pattern(regexp = "premium|surrender|netting|claim")
    private String reconScene;          // 对账场景
}
```

**响应模型 — ReconStatusResultDTO**：

```java
@Data
public class ReconStatusResultDTO {
    private String reconNo;             // 对账编号
    private String reconState;          // 当前状态
    private List<FileInfo> files;       // 文件列表

    @Data
    public static class FileInfo {
        private String batchId;         // 批次号
        private String fileName;        // 文件名
        private String filePath;        // 文件路径
        private Integer recordCount;    // 记录数
        private Integer submitStatus;   // 0/1/2
    }
}
```

## 渠道适配器接口

```java
public interface ChannelRequestAdapter {

    /**
     * 支持的渠道
     */
    ReconChannelEnum getReconChannel();

    /**
     * 处理外部传入的文件通知（提交通知/确认通知）
     * 内部应适配后路由给对应的 Processor
     */
    ApiResult<Void> handleFileNotify(ReconFileNotifyDTO request);

    /**
     * 处理外部传入的支付通知
     * 内部应适配后路由给对应的 Processor
     */
    ApiResult<Void> handlePaymentNotify(ReconPaymentNotifyDTO request);

    /**
     * 处理外部传入的状态查询
     * 内部应适配后路由给对应的 Processor
     */
    ApiResult<ReconStatusResultDTO> handleStatusQuery(ReconStatusQueryDTO request);
}
```

### 适配器职责

1. **报文转换**：将渠道特定的请求格式转换为内部通用的 DTO 模型
2. **请求路由**：通过 `ReconProcessorRegistry` 获取对应的 Processor 并分发请求
3. **防腐层**：隔离渠道特定的协议细节，保护核心业务逻辑


## 渠道标识

- 渠道身份通过请求体中 `chlCode` 字段传递
- 一个逻辑渠道可对应多个 `chl_code`（如同程渠道下有 TC001/TC002/TC003）
- 多个 chl_code 的查询逻辑在 `PolicyQueryStrategy` 实现中通过代码指定

## 新增渠道检查清单

新增一个渠道时，需要创建以下文件（不修改任何已有文件）：

| # | 文件 | 说明 |
|---|------|------|
| 1 | `XxxReconController` | 该渠道的 Controller，接收渠道格式的请求 |
| 2 | `XxxRequestAdapter implements ChannelRequestAdapter` | 报文转换 |
| 3 | `XxxReconProcessor extends AbstractInsurerInitProcessor 或 AbstractChannelInitProcessor` | 渠道处理器 |
| 4 | `XxxFileParser implements ReconFileParser` | CSV 解析 |
| 5 | `XxxFileGenerator implements ReconFileGenerator` | CSV 生成 |
| 6 | 数据库配置（可选） | 渠道级配置数据 |
