package com.aipro.chnl.service.adapter;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.tc.TcConfirmNotifyRequest;
import com.aipro.chnl.common.dto.tc.TcPaymentNotifyRequest;
import com.aipro.chnl.common.enums.FileTypeEnum;
import com.aipro.chnl.common.enums.NotifyTypeEnum;
import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.processor.AbstractReconProcessor;
import com.aipro.chnl.service.processor.ReconProcessorRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 同程渠道适配器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TongchengChannelAdapter implements ChannelRequestAdapter {

    private final ReconProcessorRegistry processorRegistry;

    // 通用格式器
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    public ReconChannelEnum getReconChannel() {
        return ReconChannelEnum.fromCode(ChannelConstants.TC);
    }

    @Override
    public ApiResult<Void> handleFileNotify(ReconFileNotifyDTO request) {
        // 请求委托给具体的 Processor 处理
        // 获取 Tc Netting 处理器
        AbstractReconProcessor processor = processorRegistry.getProcessor(getReconChannel().getCode(), request.getReconScene());

        if (NotifyTypeEnum.SUBMIT.getCode().equals(request.getNotifyType())) {
            processor.processSubmit(request);
        } else if (NotifyTypeEnum.CONFIRM.getCode().equals(request.getNotifyType())) {
            processor.processConfirm(request);
        }

        return ApiResult.success();
    }

    @Override
    public ApiResult<Void> handlePaymentNotify(ReconPaymentNotifyDTO request) {
        // 同程在确认通知和支付通知里，业务上其实都是在对 netting 场景做操作
        AbstractReconProcessor processor = processorRegistry.getProcessor(getReconChannel().getCode(), ReconSceneEnum.NETTING.getCode());
        return processor.processPayment(request);
    }

    @Override
    public ApiResult<com.aipro.chnl.common.dto.ReconStatusResultDTO> handleStatusQuery(com.aipro.chnl.common.dto.ReconStatusQueryDTO request) {
        AbstractReconProcessor processor = processorRegistry.getProcessor(getReconChannel().getCode(), request.getReconScene());
        return processor.processStatusQuery(request);
    }

    /**
     * 将同程的 TcConfirmNotifyRequest 转换为内部通用的 ReconFileNotifyDTO
     */
    public ReconFileNotifyDTO convertToConfirmNotify(TcConfirmNotifyRequest tcReq) {
        ReconFileNotifyDTO dto = new ReconFileNotifyDTO();
        dto.setChlCode(getReconChannel().getCode());
        dto.setNotifyType(NotifyTypeEnum.CONFIRM.getCode());
        dto.setReconScene(ReconSceneEnum.NETTING.getCode()); // 根据设计，此处报文隐式表达为 netting

        dto.setReconDate(tcReq.getBillingDate());
        dto.setReconStartTm(LocalDateTime.parse(tcReq.getBillingStartTime(), TIME_FORMATTER));
        dto.setReconEndTm(LocalDateTime.parse(tcReq.getBillingEndTime(), TIME_FORMATTER));

        // 组装文件列表
        List<ReconFileNotifyDTO.FileItem> files = new ArrayList<>();

        if (StringUtils.hasText(tcReq.getMatchFile())) {
            ReconFileNotifyDTO.FileItem matchItem = new ReconFileNotifyDTO.FileItem();
            matchItem.setFileName(extractFileName(tcReq.getMatchFile()));
            matchItem.setFilePath(tcReq.getMatchFile());
            matchItem.setFileType(FileTypeEnum.MATCH.getCode());
            matchItem.setRecordCount(tcReq.getMatchCount() != null ? tcReq.getMatchCount() : 0);
            files.add(matchItem);
        }

        if (StringUtils.hasText(tcReq.getDisMatchFile())) {
            ReconFileNotifyDTO.FileItem disMatchItem = new ReconFileNotifyDTO.FileItem();
            disMatchItem.setFileName(extractFileName(tcReq.getDisMatchFile()));
            disMatchItem.setFilePath(tcReq.getDisMatchFile());
            disMatchItem.setFileType(FileTypeEnum.DISMATCH.getCode());
            disMatchItem.setRecordCount(tcReq.getDisMatchCount() != null ? tcReq.getDisMatchCount() : 0);
            files.add(disMatchItem);
        }

        dto.setFiles(files);
        return dto;
    }

    /**
     * 将同程的 TcPaymentNotifyRequest 转换为内部通用的 ReconPaymentNotifyDTO
     */
    public ReconPaymentNotifyDTO convertToPaymentNotify(TcPaymentNotifyRequest tcReq, String confirmBatchId) {
        ReconPaymentNotifyDTO dto = new ReconPaymentNotifyDTO();
        dto.setChlCode(getReconChannel().getCode());
        try {
            dto.setPayTime(LocalDateTime.parse(tcReq.getPayTime(), TIME_FORMATTER));
        } catch (Exception e) {
            log.warn("无法解析时间，使用当前时间代替: {}", tcReq.getPayTime());
            dto.setPayTime(LocalDateTime.now());
        }
        dto.setPayFlowId(tcReq.getSerialNumber());
        dto.setPayAmount(tcReq.getPayAmount());
        
        // 保代发起支付时并不会提供账户明细，我们存个占位，真正的内部结算银行账户信息应由基础平台配置
        dto.setPayerName("同程渠道");
        dto.setPayerAccount("unknown");
        dto.setPayerBank("unknown");
        dto.setPayeeName("保司");
        dto.setPayeeAccount("unknown");
        dto.setPayeeBank("unknown");

        // 绑定批次号（由于支付请求报文中没有直接的批次号，我们在Controller层查询出来传递进来）
        if (confirmBatchId != null) {
            dto.setConfirmBatchIds(Collections.singletonList(confirmBatchId));
        }
        
        return dto;
    }

    private String extractFileName(String path) {
        if (!StringUtils.hasText(path)) return "";
        int index = path.lastIndexOf("/");
        return index >= 0 ? path.substring(index + 1) : path;
    }
}
