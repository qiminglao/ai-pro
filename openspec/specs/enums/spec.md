# 枚举定义

## Overview

所有业务枚举的完整定义。每个枚举类位于 `com.aipro.chnl.common.enums` 包下。

## ReconChannelEnum（渠道枚举）

```java
public enum ReconChannelEnum {
    TONGCHENG("tc", "同程"),
    BYTE("byte", "字节");

    private final String code;
    private final String desc;
}
```

|| code | desc | 说明 |
|------|------|------|
| `tc` | 同程 | 同程旅游网渠道 |
| `byte` | 字节 | 字节跳动渠道 |

> 注意：渠道编码作为 Processor 和 Adapter 的路由键，必须全局唯一。

## ReconSceneEnum（对账场景）

```java
public enum ReconSceneEnum {
    PREMIUM("premium", "投保费对账"),
    SURRENDER("surrender", "退保费对账"),
    NETTING("netting", "轧差对账"),
    CLAIM("claim", "理赔款对账");

    private final String code;
    private final String desc;
}
```

| code | desc | confirm后路径 |
|------|------|--------------|
| `premium` | 投保费对账 | confirm → payment → writeOff → completed |
| `surrender` | 退保费对账 | confirm → writeOff → completed |
| `netting` | 轧差对账 | premium>0 → payment；≤0 → payment_pending |
| `claim` | 理赔款对账 | confirm → writeOff → completed |

## ReconStateEnum（任务状态）

```java
public enum ReconStateEnum {
    SUBMIT("submit", "提交阶段"),
    CONFIRM("confirm", "确认阶段"),
    PAYMENT("payment", "支付阶段"),
    PAYMENT_PENDING("payment_pending", "支付挂起"),
    WRITE_OFF("writeOff", "核销阶段"),
    COMPLETED("completed", "已完成"),
    MANUAL_CLOSED("manual_closed", "人工关闭");

    private final String code;
    private final String desc;
}
```

## ReconModeEnum（对账模式）

```java
public enum ReconModeEnum {
    INSURER_INIT("insurer_init", "保司发起"),
    CHANNEL_INIT("channel_init", "渠道发起");

    private final String code;
    private final String desc;
}
```

## NotifyTypeEnum（通知类型）

```java
public enum NotifyTypeEnum {
    SUBMIT("submit", "保代提交通知"),
    CONFIRM("confirm", "保代确认通知");

    private final String code;
    private final String desc;
}
```

## SubmitStatusEnum（提交状态）

```java
public enum SubmitStatusEnum {
    PENDING(0, "待处理"),
    PARSED(1, "解析成功"),
    FAILED(2, "解析失败");

    private final int code;
    private final String desc;
}
```

## ConfirmStatusEnum（确认状态）

```java
public enum ConfirmStatusEnum {
    MISMATCH(0, "不匹配"),
    MATCH(1, "匹配");

    private final int code;
    private final String desc;
}
```

## PlyStatusEnum（保单状态）

```java
public enum PlyStatusEnum {
    INSURE(1, "出保"),
    SURRENDER(2, "退保");

    private final int code;
    private final String desc;
}
```

## PaymentStatusEnum（支付状态）

```java
public enum PaymentStatusEnum {
    UNPAID(0, "未支付"),
    PAID(1, "已支付");

    private final int code;
    private final String desc;
}
```

## WriteOffStatusEnum（核销状态）

```java
public enum WriteOffStatusEnum {
    NOT_WRITE_OFF(0, "未核销"),
    WRITE_OFF(1, "已核销");

    private final int code;
    private final String desc;
}
```

## VerifyStatusEnum（校验状态）

```java
public enum VerifyStatusEnum {
    FAILED(0, "核算未通过"),
    PASSED(1, "核算通过");

    private final int code;
    private final String desc;
}
```

## PaymentSourceEnum（支付来源）

```java
public enum PaymentSourceEnum {
    ONLINE("online", "线上打款"),
    OFFLINE("offline", "线下打款");

    private final String code;
    private final String desc;
}
```

## AuditActionEnum（审计动作）

```java
public enum AuditActionEnum {
    CREATE("CREATE", "创建记录"),
    STATE_CHANGE("STATE_CHANGE", "状态变更"),
    MANUAL_WRITE_OFF("MANUAL_WRITE_OFF", "手工核销"),
    OFFLINE_PAYMENT("OFFLINE_PAYMENT", "线下打款补录"),
    SKIP_PAYMENT("SKIP_PAYMENT", "跳过支付"),
    REPARSE("REPARSE", "重新解析");

    private final String code;
    private final String desc;
}
```

## FileTypeEnum（文件类型）

```java
public enum FileTypeEnum {
    SUBMIT("submit", "提交文件"),
    MATCH("match", "匹配文件"),
    DISMATCH("dismatch", "不匹配文件");

    private final String code;
    private final String desc;
}
```

## ErrorCodeEnum（错误码）

```java
public enum ErrorCodeEnum {
    SUCCESS("0000", "成功"),
    PARAM_INVALID("1001", "参数校验失败"),
    CHANNEL_NOT_FOUND("1002", "渠道编码不存在"),
    RECON_NOT_FOUND("1003", "对账编号不存在"),
    RECON_DUPLICATE("1004", "对账编号已存在"),
    STATE_INVALID("1005", "状态不允许当前操作"),
    FILE_PARSE_ERROR("1006", "文件解析失败"),
    PAYMENT_VERIFY_FAIL("1007", "支付校验不通过"),
    SYSTEM_ERROR("9999", "系统内部错误");

    private final String code;
    private final String message;
}
```

## 公共约定

- 所有枚举类必须包含 `code` 和 `desc`（或 `message`）两个字段
- 所有枚举类必须提供 `public static XxxEnum fromCode(String/int code)` 静态方法
- `fromCode` 找不到对应值时抛出 `IllegalArgumentException`
- 数据库中存储枚举的 `code` 值，不存储枚举名
