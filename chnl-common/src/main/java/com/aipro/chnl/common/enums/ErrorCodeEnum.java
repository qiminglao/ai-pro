package com.aipro.chnl.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
@AllArgsConstructor
public enum ErrorCodeEnum {

    SUCCESS("0000", "成功"),
    PARAM_INVALID("1001", "参数校验失败"),
    CHANNEL_NOT_FOUND("1002", "渠道编码不存在"),
    RECON_NOT_FOUND("1003", "对账编号不存在"),
    RECON_DUPLICATE("1004", "对账编号已存在"),
    STATE_INVALID("1005", "状态不允许当前操作"),
    FILE_PARSE_ERROR("1006", "文件解析失败"),
    PAYMENT_VERIFY_FAIL("1007", "支付校验不通过"),
    SYSTEM_ERROR("9999", "系统内部错误");

    private final String code;
    private final String message;

    public static ErrorCodeEnum fromCode(String code) {
        for (ErrorCodeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的错误码: " + code);
    }
}
