package com.aipro.chnl.common.dto.tc;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 接收同程打款成功通知 请求模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcPaymentNotifyRequest {

    /** 支付时间,格式yyyyMMddHHmmss */
    @NotBlank(message = "支付时间不能为空")
    private String payTime;

    /** 银行交易流水 */
    @NotBlank(message = "交易流水号不能为空")
    private String serialNumber;

    /** 支付金额 */
    @NotNull(message = "支付金额不能为空")
    private BigDecimal payAmount;
}
