package com.aipro.chnl.service.strategy.payment.impl;

import com.aipro.chnl.service.strategy.payment.PaymentVerifier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 默认支付校验策略（默认信任金额，仅返回 true）
 * 实际比对在主流程或后续拓展中做严格比对。
 */
@Component
public class DefaultPaymentVerifier implements PaymentVerifier {

    @Override
    public boolean verify(BigDecimal payAmount, List<String> confirmBatchIds) {
        // 后续可结合银行流水比对。当前默认通过 L1/L2 即可
        return true;
    }
}
