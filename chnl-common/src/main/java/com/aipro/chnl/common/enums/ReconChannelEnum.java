package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 渠道枚举
 */
@Getter
@AllArgsConstructor
public enum ReconChannelEnum {

    TONGCHENG("tc", "同程"),
    BYTE("byte", "字节");

    private final String code;
    private final String desc;

    public static ReconChannelEnum fromCode(String code) {
        for (ReconChannelEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的渠道: " + code);
    }
}
