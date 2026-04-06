package com.aipro.chnl.common.dto.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 线下打款补录请求模型
 */
@Data
public class OfflinePaymentRequest {

    @NotBlank(message = "对账编号不能为空")
    private String reconNo;

    @NotNull(message = "支付时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @NotNull(message = "支付金额不能为空")
    private BigDecimal payAmount;

    @NotBlank(message = "银行流水号不能为空")
    private String payFlowId;

    @NotEmpty(message = "确认批次号列表不能为空")
    private List<String> confirmBatchIds;

    @NotBlank(message = "操作人不能为空")
    private String operator;

    @NotBlank(message = "操作原因不能为空")
    private String reason;
}
