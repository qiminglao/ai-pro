package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 保单状态枚举
 */
@Getter
@AllArgsConstructor
public enum PlyStatusEnum {

    INSURE(1, "出保"),
    SURRENDER(2, "退保");

    private final int code;
    private final String desc;

    public static PlyStatusEnum fromCode(int code) {
        for (PlyStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的保单状态: " + code);
    }
}
