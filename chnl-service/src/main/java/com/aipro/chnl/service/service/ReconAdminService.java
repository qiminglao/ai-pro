package com.aipro.chnl.service.service;

import com.aipro.chnl.common.model.ApiResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 运维管理服务
 */
public interface ReconAdminService {

    /**
     * 手工核销
     */
    ApiResult<Void> manualWriteOff(String reconNo, String confirmBatchId, String operator, String reason);

    /**
     * 线下打款补录
     */
    ApiResult<Void> offlinePayment(String reconNo, LocalDateTime payTime, BigDecimal payAmount,
                                   String payFlowId, List<String> confirmBatchIds,
                                   String operator, String reason);

    /**
     * 跳过支付
     */
    ApiResult<Void> skipPayment(List<String> reconNos, String operator, String reason);

    /**
     * 状态修正
     */
    ApiResult<Void> fixState(String reconNo, String targetState, String operator, String reason);

    /**
     * 重新解析
     */
    ApiResult<Void> reparse(String reconNo, String batchId, String operator, String reason);
}
