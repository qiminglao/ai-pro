package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 校验状态枚举
 */
@Getter
@AllArgsConstructor
public enum VerifyStatusEnum {

    FAILED(0, "核算未通过"),
    PASSED(1, "核算通过");

    private final int code;
    private final String desc;

    public static VerifyStatusEnum fromCode(int code) {
        for (VerifyStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的校验状态: " + code);
    }
}
