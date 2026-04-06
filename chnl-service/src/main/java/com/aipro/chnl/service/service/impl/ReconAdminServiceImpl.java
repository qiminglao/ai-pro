package com.aipro.chnl.service.service.impl;

import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.service.ReconAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconAdminServiceImpl implements ReconAdminService {

    @Override
    public ApiResult<Void> manualWriteOff(String reconNo, String confirmBatchId, String operator, String reason) {
        // 预留空实现
        return ApiResult.success(null);
    }

    @Override
    public ApiResult<Void> offlinePayment(String reconNo, LocalDateTime payTime, BigDecimal payAmount, String payFlowId, List<String> confirmBatchIds, String operator, String reason) {
        // 预留空实现
        return ApiResult.success(null);
    }

    @Override
    public ApiResult<Void> skipPayment(List<String> reconNos, String operator, String reason) {
        // 预留空实现
        return ApiResult.success(null);
    }

    @Override
    public ApiResult<Void> fixState(String reconNo, String targetState, String operator, String reason) {
        // 预留空实现
        return ApiResult.success(null);
    }

    @Override
    public ApiResult<Void> reparse(String reconNo, String batchId, String operator, String reason) {
        // 预留空实现
        return ApiResult.success(null);
    }
}
