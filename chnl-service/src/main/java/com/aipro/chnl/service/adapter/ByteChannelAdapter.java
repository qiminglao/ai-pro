package com.aipro.chnl.service.adapter;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.ReconStatusQueryDTO;
import com.aipro.chnl.common.dto.ReconStatusResultDTO;
import com.aipro.chnl.common.dto.bytedance.ByteFileNotifyRequest;
import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.processor.AbstractReconProcessor;
import com.aipro.chnl.service.processor.ReconProcessorRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 字节跳动渠道适配器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ByteChannelAdapter implements ChannelRequestAdapter {

    private final ReconProcessorRegistry processorRegistry;

    @Override
    public ReconChannelEnum getReconChannel() {
        return ReconChannelEnum.fromCode(ChannelConstants.BYTE);
    }

    @Override
    public ApiResult<Void> handleFileNotify(ReconFileNotifyDTO request) {
        AbstractReconProcessor processor = processorRegistry.getProcessor(getReconChannel().getCode(), request.getReconScene());
        processor.processSubmit(request);
        return ApiResult.success();
    }

    @Override
    public ApiResult<Void> handlePaymentNotify(ReconPaymentNotifyDTO request) {
        AbstractReconProcessor processor = processorRegistry.getProcessor(getReconChannel().getCode(), ReconSceneEnum.NETTING.getCode());
        return processor.processPayment(request);
    }

    @Override
    public ApiResult<ReconStatusResultDTO> handleStatusQuery(ReconStatusQueryDTO request) {
        AbstractReconProcessor processor = processorRegistry.getProcessor(getReconChannel().getCode(), request.getReconScene());
        return processor.processStatusQuery(request);
    }

    /**
     * 将字节跳动的 ByteFileNotifyRequest 转换为内部通用的 ReconFileNotifyDTO
     * 精简职责：仅做物理映射，这类业务逻辑（如日期推导）下沉至 Processor。
     */
    public ReconFileNotifyDTO convertToNotifyDTO(ByteFileNotifyRequest request) {
        ReconFileNotifyDTO notifyDTO = new ReconFileNotifyDTO();
        notifyDTO.setChlCode(getReconChannel().getCode());
        notifyDTO.setNotifyType("submit");
        notifyDTO.setReconScene(request.getSceneCode());
        notifyDTO.setReconDate(request.getBatchNo()); // 原始传值，不做脆弱解析

        // 生成流水号占位，由 Processor 决定最终业务编号
        notifyDTO.setReconNo(getReconChannel().getCode().toUpperCase() + "-" + request.getBatchNo());

        ReconFileNotifyDTO.FileItem fileItem = new ReconFileNotifyDTO.FileItem();
        fileItem.setFileName(request.getBatchNo() + ".zip");
        fileItem.setFilePath(request.getFileUrl());
        fileItem.setFileType("submit");
        fileItem.setRecordCount(0);

        notifyDTO.setFiles(Collections.singletonList(fileItem));
        return notifyDTO;
    }
}
