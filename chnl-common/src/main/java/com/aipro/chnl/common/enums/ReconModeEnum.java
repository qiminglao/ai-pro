package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 对账模式枚举
 */
@Getter
@AllArgsConstructor
public enum ReconModeEnum {

    INSURER_INIT("insurer_init", "保司发起"),
    CHANNEL_INIT("channel_init", "渠道发起");

    private final String code;
    private final String desc;

    public static ReconModeEnum fromCode(String code) {
        for (ReconModeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的对账模式: " + code);
    }
}
