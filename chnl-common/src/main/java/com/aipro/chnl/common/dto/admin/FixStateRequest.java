package com.aipro.chnl.common.dto.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 状态修正请求模型
 */
@Data
public class FixStateRequest {

    @NotBlank(message = "对账编号不能为空")
    private String reconNo;

    @NotBlank(message = "目标状态不能为空")
    @Pattern(regexp = "submit|confirm|payment|payment_pending|writeOff|completed|manual_closed")
    private String targetState;

    @NotBlank(message = "操作人不能为空")
    private String operator;

    @NotBlank(message = "操作原因不能为空")
    private String reason;
}
