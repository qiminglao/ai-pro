package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知类型枚举
 */
@Getter
@AllArgsConstructor
public enum NotifyTypeEnum {

    SUBMIT("submit", "保代提交通知"),
    CONFIRM("confirm", "保代确认通知");

    private final String code;
    private final String desc;

    public static NotifyTypeEnum fromCode(String code) {
        for (NotifyTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的通知类型: " + code);
    }
}
