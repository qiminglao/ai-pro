package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 确认状态枚举
 */
@Getter
@AllArgsConstructor
public enum ConfirmStatusEnum {

    MISMATCH(0, "不匹配"),
    MATCH(1, "匹配");

    private final int code;
    private final String desc;

    public static ConfirmStatusEnum fromCode(int code) {
        for (ConfirmStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的确认状态: " + code);
    }
}
