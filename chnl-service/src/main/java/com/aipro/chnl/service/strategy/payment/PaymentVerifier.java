package com.aipro.chnl.service.strategy.payment;

import java.math.BigDecimal;
import java.util.List;

/**
 * 支付校验策略
 */
public interface PaymentVerifier {

    /**
     * 校验打款金额
     * @param payAmount       保代声称的打款金额
     * @param confirmBatchIds 关联的确认批次号
     * @return true=校验通过, false=校验不通过
     */
    boolean verify(BigDecimal payAmount, List<String> confirmBatchIds);
}
