package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 提交状态枚举
 */
@Getter
@AllArgsConstructor
public enum SubmitStatusEnum {

    PENDING(0, "待处理"),
    PARSED(1, "解析成功"),
    FAILED(2, "解析失败");

    private final int code;
    private final String desc;

    public static SubmitStatusEnum fromCode(int code) {
        for (SubmitStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的提交状态: " + code);
    }
}
