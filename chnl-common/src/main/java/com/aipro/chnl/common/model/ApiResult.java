package com.aipro.chnl.common.model;

import lombok.Data;

/**
 * 统一响应体
 */
@Data
public class ApiResult<T> {

    /** 响应码，"0000"=成功 */
    private String code;

    /** 提示信息 */
    private String message;

    /** 响应数据 */
    private T data;

    public ApiResult() {
    }

    public ApiResult(String code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>("0000", "成功", data);
    }

    public static <T> ApiResult<T> success() {
        return success(null);
    }

    public static <T> ApiResult<T> fail(String code, String message) {
        return new ApiResult<>(code, message, null);
    }
}
