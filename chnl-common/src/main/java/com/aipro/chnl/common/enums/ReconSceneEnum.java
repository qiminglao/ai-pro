package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 对账场景枚举
 */
@Getter
@AllArgsConstructor
public enum ReconSceneEnum {

    PREMIUM("premium", "投保费对账"),
    SURRENDER("surrender", "退保费对账"),
    NETTING("netting", "轧差对账"),
    CLAIM("claim", "理赔款对账");

    private final String code;
    private final String desc;

    public static ReconSceneEnum fromCode(String code) {
        for (ReconSceneEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的对账场景: " + code);
    }
}
