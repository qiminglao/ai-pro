# 对账核心流程

## Overview

保司与保代之间，因代收保费产生的定期批量对账结算系统。采用 T+1 或 T+2 批量结算模式。

## 对账模式

通过渠道维度的代码配置决定使用哪种模式。两种模式共用同一套数据模型。

### 模式1：保司发起（Insurer-Initiated）

```
1. [XXLJob 定时任务] 保司系统生成 recon_task (state=submit)
2. [保司系统] 调用 PolicyQueryStrategy 查询投退保清单
3. [保司系统] 调用 ReconFileGenerator 生成 CSV 文件
4. [保司系统] 通过 SftpClient 上传文件至 SFTP
5. [保司系统] 写入 recon_submit + recon_submit_detail
6. [保代] 通过 SFTP 下载文件，进行比对
7. [保代] 上传确认文件(match/dismatch)至 SFTP
8. [保代] 调用接口1（文件通知），notifyType=confirm
9. [保司系统] 收到通知，下载确认文件，解析写入 recon_confirm + recon_confirm_detail
10. [保司系统] 根据 recon_scene 判断下一步（见状态机）
11. [保代] 打款后调用接口2（打款通知）
12. [保司系统] 写入 recon_payment，执行支付校验
13. [保司系统] 调用 WriteOffExecutor 做核销
```

### 模式2：渠道发起（Channel-Initiated）

```
1. [保代] 生成投退保清单文件，上传至 SFTP
2. [保代] 调用接口1（文件通知），notifyType=submit
3. [保司系统] 收到通知，创建 recon_task (state=submit)，recon_no 由保代传入
4. [保司系统] 通过 SftpClient 下载文件
5. [保司系统] 调用 ReconFileParser 解析文件，写入 recon_submit + recon_submit_detail
6. [保司系统] 调用 ReconcileStrategy 进行比对
7. [保司系统] 调用 ReconFileGenerator 生成确认文件(match/dismatch)
8. [保司系统] 上传确认文件至 SFTP，写入 recon_confirm + recon_confirm_detail
9. [保代] 调用接口3（状态查询），获取文件路径
10. [保代] 下载确认文件，确认无误后打款
11. [保代] 调用接口2（打款通知）
12. [保司系统] 写入 recon_payment，执行支付校验
13. [保司系统] 调用 WriteOffExecutor 做核销
```

## 对账场景 (recon_scene)

| 值 | 含义 | confirm 后路径 | 说明 |
|---|------|---------------|------|
| `premium` | 投保费对账 | confirm → payment → writeOff → completed | 保代代收投保费，需向保司付款 |
| `surrender` | 退保费对账 | confirm → writeOff → completed | 退保款从保司退给客户，保代与保司之间无资金流转 |
| `netting` | 轧差对账 | 见下方 netting 规则 | 投保费和退保费合并结算，按净额支付 |
| `claim` | 理赔款对账 | confirm → writeOff → completed | 仅核对理赔数据一致性，无资金流转 |

### netting 场景的 confirm 后判定规则

```
GIVEN recon_scene = "netting"
WHEN  该 task 下所有 confirm_status=1 的 recon_confirm.premium 求和得到 total_premium
THEN
  IF total_premium > 0   → task.recon_state = "payment"（保代欠保司钱，等待打款）
  IF total_premium <= 0  → task.recon_state = "payment_pending"（保司欠保代或持平，挂起）
```

## 状态机

### 合法状态转移表 (recon_task.recon_state)

以下是**全部合法的状态转移**。未列出的转移视为非法，系统必须校验并拒绝。

| 当前状态 | 目标状态 | 触发条件 |
|---------|---------|---------|
| `submit` | `confirm` | 所有 recon_submit.submit_status != 0（没有待处理的提交） |
| `confirm` | `payment` | recon_scene=premium；或 recon_scene=netting 且 total_premium > 0 |
| `confirm` | `writeOff` | recon_scene=surrender 或 recon_scene=claim |
| `confirm` | `payment_pending` | recon_scene=netting 且 total_premium <= 0 |
| `payment` | `writeOff` | 收到打款通知且 verify_status=1 |
| `payment_pending` | `payment` | 跨日累计 total_premium > 0（由保代打款通知触发） |
| `payment_pending` | `writeOff` | 运维接口 skip-payment |
| `payment_pending` | `manual_closed` | 运维接口 |
| `writeOff` | `completed` | WriteOffExecutor 执行完成 |
| 任意状态 | `manual_closed` | 运维接口 fix-state |

### recon_submit.submit_status

| 值 | 含义 | 转移规则 |
|----|------|---------|
| `0` | 待处理 | 初始状态，写入时默认值 |
| `1` | 解析成功 | ReconFileParser 解析完成且无异常 |
| `2` | 解析失败 | ReconFileParser 解析过程抛出异常 |

### recon_confirm.confirm_status

| 值 | 含义 |
|----|------|
| `0` | 不匹配 — 明细比对存在差异 |
| `1` | 匹配 — 明细比对完全一致 |

### recon_confirm_detail.confirm_status

| 值 | 含义 |
|----|------|
| `0` | 不匹配 |
| `1` | 匹配 |

### recon_confirm_detail.payment_status

| 值 | 含义 |
|----|------|
| `0` | 未支付（默认） |
| `1` | 已支付（收到打款通知且校验通过后批量更新） |

### recon_confirm_detail.writeOff_status

| 值 | 含义 |
|----|------|
| `0` | 未核销（默认） |
| `1` | 已核销（WriteOffExecutor 执行后更新） |

### recon_payment.verify_status

| 值 | 含义 |
|----|------|
| `0` | 核算未通过（L1 或 L2 校验失败） |
| `1` | 核算通过 |

### recon_payment.source

| 值 | 含义 |
|----|------|
| `online` | 保代通过接口通知的线上打款（默认） |
| `offline` | 运维通过管理接口补录的线下打款 |

## 金额核算规则

### recon_confirm 金额汇总

```
GIVEN 一个 recon_confirm 关联的所有 recon_confirm_detail（confirm_status=1 的记录）
WHEN  系统计算汇总金额
THEN
  premium_in  = SUM(detail.premium) WHERE detail.ply_status = 1（出保）
  premium_out = ABS(SUM(detail.premium)) WHERE detail.ply_status = 2（退保）
  premium     = premium_in - premium_out
```

> 注意：`premium_in` 和 `premium_out` 均为正数。`premium` 可以为负数。

### 不匹配处理

```
GIVEN 明细比对后存在 confirm_status=0 的记录
WHEN  系统处理不匹配记录
THEN
  1. 通过 AlertNotifier 发出告警（当前为 @Slf4j WARN 日志）
  2. 不匹配的记录不阻断主流程
  3. confirm_status=1 的匹配记录继续参与后续支付/核销流程
```

## 支付校验规则

### L1 总额校验

```
GIVEN 收到打款通知，关联 confirm_batch_ids = [CFM-001, CFM-002]
WHEN  系统执行 L1 校验
THEN
  expected = SUM(recon_confirm.premium) WHERE batch_id IN confirm_batch_ids AND confirm_status = 1
  IF pay_amount == expected → verify_status = 1
  IF pay_amount != expected → verify_status = 0, 触发 AlertNotifier
```

### L2 分类校验

```
GIVEN L1 校验通过
WHEN  系统执行 L2 校验
THEN
  total_in  = SUM(recon_confirm.premium_in)  WHERE batch_id IN confirm_batch_ids
  total_out = SUM(recon_confirm.premium_out) WHERE batch_id IN confirm_batch_ids
  验证 total_in - total_out == pay_amount
  结果仅记录日志，不影响 verify_status
```

## 轧差 ≤ 0 跨日累计规则

```
GIVEN 渠道 X 的 netting 对账
  Day 1: RECON-001, confirm 完成, premium = -500 → state = payment_pending
  Day 2: RECON-002, confirm 完成, premium = -200 → state = payment_pending

WHEN  Day 3: RECON-003, confirm 完成, premium = 1000
THEN
  系统查询渠道 X 所有 state=payment_pending 的 task 的 confirm 批次
  累计金额 = (-500) + (-200) + 1000 = 300 > 0
  RECON-003 state = payment（等待保代打款）
  保代打款 300，confirm_batch_ids = {CFM-001, CFM-002, CFM-003}
  打款校验通过后，RECON-001/002/003 三个 task 全部推进到 writeOff → completed
```

```
GIVEN 连续 N 日累计仍 ≤ 0
WHEN  运维决定人工干预
THEN  调用运维接口 skip-payment，传入 reconNos 列表
      所有涉及的 task → writeOff → completed（或 manual_closed）
      audit_log 记录 action=SKIP_PAYMENT
```

## 核销规则

```
GIVEN task.recon_state = "writeOff"
WHEN  系统执行核销
THEN
  1. 调用 WriteOffExecutor.execute(reconNo, confirmBatchId)（当前空方法）
  2. 更新关联的 recon_confirm_detail.writeOff_status = 1（仅 confirm_status=1 的记录）
  3. 更新 recon_confirm_detail.payment_status = 1（如果经历了 payment 阶段）
  4. 检查 task 下所有 confirm_detail 是否全部 writeOff_status=1
  5. 如果全部核销完成 → task.recon_state = "completed"
  6. 写入 audit_log
```

## 关系模型

```
recon_task (1)
├── recon_submit (N) — 通过 recon_no 关联
│   └── recon_submit_detail (N) — 通过 recon_no + batch_id 关联
├── recon_confirm (N) — 通过 recon_no 关联
│   └── recon_confirm_detail (N) — 通过 recon_no + batch_id 关联
└── recon_payment (N) — 通过 confirm_batch_ids ARRAY 关联 recon_confirm.batch_id
```

- task : submit = 1 : N（一个任务可能对应多个提交文件）
- task : confirm = 1 : N（一个任务可能对应多个确认文件）
- task : payment = 1 : N（一个任务可能对应多次支付）
- payment 可以跨 task 关联 confirm（轧差跨日累计场景）

## recon_no 生成规则

| 模式 | 规则 | 示例 |
|------|------|------|
| 保司发起 | 系统生成：`yyyyMMddHHmmss` + 6位随机数，全局唯一 | `20260310143052816234` |
| 保代发起 | 接受保代在文件通知中传入的 `reconNo`，系统校验在 recon_task 表中唯一 | 保代自定义格式 |

## batch_id 生成规则

| 表 | 规则 | 示例 |
|----|------|------|
| recon_submit.batch_id | `SUB-` + recon_no + `-` + 3位序号 | `SUB-20260310143052816234-001` |
| recon_confirm.batch_id | `CFM-` + recon_no + `-` + 3位序号 | `CFM-20260310143052816234-001` |
