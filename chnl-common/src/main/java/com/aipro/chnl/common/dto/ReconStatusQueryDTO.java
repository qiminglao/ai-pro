package com.aipro.chnl.common.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 状态查询请求通用模型
 */
@Data
public class ReconStatusQueryDTO {

    @NotBlank(message = "渠道编码不能为空")
    private String chlCode;

    @NotBlank(message = "对账日期不能为空")
    @Pattern(regexp = "\\d{8}", message = "对账日期格式必须为yyyyMMdd")
    private String reconDate;

    @NotBlank(message = "对账场景不能为空")
    @Pattern(regexp = "premium|surrender|netting|claim", message = "未知的对账场景")
    private String reconScene;
}
