package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 对账任务状态枚举
 */
@Getter
@AllArgsConstructor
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

    public static ReconStateEnum fromCode(String code) {
        for (ReconStateEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的对账状态: " + code);
    }
}
