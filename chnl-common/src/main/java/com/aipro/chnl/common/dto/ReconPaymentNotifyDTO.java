package com.aipro.chnl.common.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 打款通知通用模型
 */
@Data
public class ReconPaymentNotifyDTO {

    @NotBlank(message = "渠道编码不能为空")
    private String chlCode;

    @NotNull(message = "支付时间不能为空")
    private LocalDateTime payTime;

    @NotBlank(message = "银行交易流水号不能为空")
    private String payFlowId;

    /** 渠道内部支付批次号 */
    private String chnlPayNo;

    @NotNull(message = "支付金额不能为空")
    private BigDecimal payAmount;

    @NotBlank(message = "付款方户名不能为空")
    private String payerName;

    @NotBlank(message = "付款方账号不能为空")
    private String payerAccount;

    @NotBlank(message = "付款方银行不能为空")
    private String payerBank;

    @NotBlank(message = "收款方户名不能为空")
    private String payeeName;

    @NotBlank(message = "收款方账号不能为空")
    private String payeeAccount;

    @NotBlank(message = "收款方银行不能为空")
    private String payeeBank;

    @NotEmpty(message = "确认批次号列表不能为空")
    private List<String> confirmBatchIds;
}
