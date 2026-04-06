package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付来源枚举
 */
@Getter
@AllArgsConstructor
public enum PaymentSourceEnum {

    ONLINE("online", "线上打款"),
    OFFLINE("offline", "线下打款");

    private final String code;
    private final String desc;

    public static PaymentSourceEnum fromCode(String code) {
        for (PaymentSourceEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的支付来源: " + code);
    }
}
