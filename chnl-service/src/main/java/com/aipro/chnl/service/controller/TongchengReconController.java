package com.aipro.chnl.service.controller;

import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.tc.TcConfirmNotifyRequest;
import com.aipro.chnl.common.dto.tc.TcPaymentNotifyRequest;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.adapter.TongchengChannelAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 同程渠道对外接口
 */
@Slf4j
@RestController
@RequestMapping("/v1/tc/recon")
@RequiredArgsConstructor
public class TongchengReconController {

    private final TongchengChannelAdapter tongchengChannelAdapter;

    /**
     * 接收保代数据已准备通知（确认通知）
     */
    @PostMapping("/confirm")
    public ApiResult<Void> confirmNotify(@Validated @RequestBody TcConfirmNotifyRequest request) {
        log.info("收到同程数据准备通知: {}", request);
        // 适配并抛给通用适配器
        ReconFileNotifyDTO dto = tongchengChannelAdapter.convertToConfirmNotify(request);
        return tongchengChannelAdapter.handleFileNotify(dto);
    }

    /**
     * 接收保代打款成功通知
     */
    @PostMapping("/payment")
    public ApiResult<Void> paymentNotify(@Validated @RequestBody TcPaymentNotifyRequest request) {
        log.info("收到同程打款成功通知: {}", request);
        
        // 提示：实务中同程的 payment 回调并没有带具体的批次号或对账日期。
        // （在此前的设计规划中：打款通知中要求带 batchId，如果上游没提供，我们后续要在 Processor里查出 payment_pending 或基于渠道查询进行匹配绑定。）
        // 我们暂时将 confirmBatchId 初始化为 null，交由 Processor内部通过查最近的一个未结批次来绑定。
        ReconPaymentNotifyDTO dto = tongchengChannelAdapter.convertToPaymentNotify(request, null);
        return tongchengChannelAdapter.handlePaymentNotify(dto);
    }
}
