package com.aipro.chnl.service.controller;

import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconStatusQueryDTO;
import com.aipro.chnl.common.dto.ReconStatusResultDTO;
import com.aipro.chnl.common.dto.bytedance.ByteFileNotifyRequest;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.adapter.ByteChannelAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 字节跳动渠道对账通知接口
 */
@Slf4j
@RestController
@RequestMapping("/v1/byte/recon")
@RequiredArgsConstructor
public class ByteReconController {

    private final ByteChannelAdapter byteChannelAdapter;

    /**
     * 接收字节跳动渠道推送的文件下载通知
     */
    @PostMapping("/notify")
    public ApiResult<Void> receiveNotify(@RequestBody @Validated ByteFileNotifyRequest request) {
        log.info("接收到字节跳动渠道对账通知: {}", request);
        ReconFileNotifyDTO dto = byteChannelAdapter.convertToNotifyDTO(request);
        return byteChannelAdapter.handleFileNotify(dto);
    }

    /**
     * 字节跳动渠道状态查询接口
     */
    @GetMapping("/status")
    public ApiResult<ReconStatusResultDTO> queryStatus(@Validated ReconStatusQueryDTO request) {
        log.info("收到字节渠道状态查询请求: {}", request);
        return byteChannelAdapter.handleStatusQuery(request);
    }
}
