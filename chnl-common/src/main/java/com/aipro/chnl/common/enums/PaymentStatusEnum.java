package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付状态枚举
 */
@Getter
@AllArgsConstructor
public enum PaymentStatusEnum {

    UNPAID(0, "未支付"),
    PAID(1, "已支付");

    private final int code;
    private final String desc;

    public static PaymentStatusEnum fromCode(int code) {
        for (PaymentStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的支付状态: " + code);
    }
}
