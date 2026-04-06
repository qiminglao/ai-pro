package com.aipro.chnl.service.controller;

import com.aipro.chnl.common.dto.admin.FixStateRequest;
import com.aipro.chnl.common.dto.admin.ManualWriteOffRequest;
import com.aipro.chnl.common.dto.admin.OfflinePaymentRequest;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.service.ReconAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运维管理接口暴露
 */
@Slf4j
@RestController
@RequestMapping("/v1/admin/recon")
@RequiredArgsConstructor
public class ReconAdminController {

    private final ReconAdminService reconAdminService;

    @PostMapping("/manual-writeOff")
    public ApiResult<Void> manualWriteOff(@Validated @RequestBody ManualWriteOffRequest request) {
        log.info("接收运维手工核销请求: {}", request);
        return reconAdminService.manualWriteOff(
                request.getReconNo(), request.getConfirmBatchId(), request.getOperator(), request.getReason());
    }

    @PostMapping("/offline-payment")
    public ApiResult<Void> offlinePayment(@Validated @RequestBody OfflinePaymentRequest request) {
        log.info("接收运维线下打款补录请求: {}", request);
        return reconAdminService.offlinePayment(
                request.getReconNo(), request.getPayTime(), request.getPayAmount(), 
                request.getPayFlowId(), request.getConfirmBatchIds(), request.getOperator(), request.getReason());
    }

    @PostMapping("/fix-state")
    public ApiResult<Void> fixState(@Validated @RequestBody FixStateRequest request) {
        log.info("接收运维修改状态请求: {}", request);
        return reconAdminService.fixState(
                request.getReconNo(), request.getTargetState(), request.getOperator(), request.getReason());
    }
}
