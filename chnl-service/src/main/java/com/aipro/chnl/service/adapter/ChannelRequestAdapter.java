package com.aipro.chnl.service.adapter;

import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.ReconStatusQueryDTO;
import com.aipro.chnl.common.dto.ReconStatusResultDTO;
import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.model.ApiResult;

/**
 * 渠道请求适配器规范
 * 作为接收渠道 HTTP 回调的防腐层和转换层，供 Controller 调用。
 */
public interface ChannelRequestAdapter {

    /**
     * 支持的渠道
     */
    ReconChannelEnum getReconChannel();

    /**
     * 处理外部传入的文件通知（提交通知/确认通知）
     * 内部应适配后路由给对应的 Processor
     */
    ApiResult<Void> handleFileNotify(ReconFileNotifyDTO request);

    /**
     * 处理外部传入的支付通知
     * 内部应适配后路由给对应的 Processor
     */
    ApiResult<Void> handlePaymentNotify(ReconPaymentNotifyDTO request);

    /**
     * 处理外部传入的状态查询
     * 内部应适配后路由给对应的 Processor
     */
    ApiResult<ReconStatusResultDTO> handleStatusQuery(ReconStatusQueryDTO request);
}
