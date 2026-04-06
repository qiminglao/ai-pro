package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件类型枚举
 */
@Getter
@AllArgsConstructor
public enum FileTypeEnum {

    SUBMIT("submit", "提交文件"),
    MATCH("match", "匹配文件"),
    DISMATCH("dismatch", "不匹配文件");

    private final String code;
    private final String desc;

    public static FileTypeEnum fromCode(String code) {
        for (FileTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的文件类型: " + code);
    }
}
