package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审计动作枚举
 */
@Getter
@AllArgsConstructor
public enum AuditActionEnum {

    CREATE("CREATE", "创建记录"),
    STATE_CHANGE("STATE_CHANGE", "状态变更"),
    MANUAL_WRITE_OFF("MANUAL_WRITE_OFF", "手工核销"),
    OFFLINE_PAYMENT("OFFLINE_PAYMENT", "线下打款补录"),
    SKIP_PAYMENT("SKIP_PAYMENT", "跳过支付"),
    REPARSE("REPARSE", "重新解析");

    private final String code;
    private final String desc;

    public static AuditActionEnum fromCode(String code) {
        for (AuditActionEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的审计动作: " + code);
    }
}
