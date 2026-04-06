package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 核销状态枚举
 */
@Getter
@AllArgsConstructor
public enum WriteOffStatusEnum {

    NOT_WRITE_OFF(0, "未核销"),
    WRITE_OFF(1, "已核销");

    private final int code;
    private final String desc;

    public static WriteOffStatusEnum fromCode(int code) {
        for (WriteOffStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的核销状态: " + code);
    }
}
