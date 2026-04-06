package com.aipro.chnl.common.dto.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 手工核销请求模型
 */
@Data
public class ManualWriteOffRequest {

    @NotBlank(message = "对账编号不能为空")
    private String reconNo;

    @NotBlank(message = "确认批次号不能为空")
    private String confirmBatchId;

    @NotBlank(message = "操作人不能为空")
    private String operator;

    @NotBlank(message = "操作原因不能为空")
    private String reason;
}
