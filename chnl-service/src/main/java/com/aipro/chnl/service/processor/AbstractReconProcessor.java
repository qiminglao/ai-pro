package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.ReconStatusQueryDTO;
import com.aipro.chnl.common.dto.ReconStatusResultDTO;
import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.enums.ReconModeEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.mapper.ReconTaskMapper;
import com.aipro.chnl.service.service.ReconTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 通用对账处理器顶级抽象
 * 定义了基于状态流转的生命周期骨架。
 */
@Slf4j
public abstract class AbstractReconProcessor {

    @Autowired
    protected ReconTaskService reconTaskService;

    @Autowired
    protected ReconTaskMapper reconTaskMapper;

    @Autowired
    protected com.aipro.chnl.service.mq.ReconWriteOffProducer reconWriteOffProducer;

    /**
     * 获取支持的渠道
     */
    public abstract ReconChannelEnum getReconChannel();

    /**
     * 获取对账场景
     */
    public abstract ReconSceneEnum getReconScene();

    /**
     * 获取对账模式（保司发起 / 渠道发起）
     */
    public abstract ReconModeEnum getReconMode();

    /**
     * 执行提交流程 (对应 submit 阶段)
     * 对于保司发起：保司主动生成账单推给保代
     * 对于渠道发起：接收渠道传来的账单并落库解析
     */
    public abstract void processSubmit(ReconFileNotifyDTO request);

    /**
     * 执行确认流程 (对应 confirm 阶段)
     * 对于保司发起：接收渠道的确认结果，解析落库
     * 对于渠道发起：保司主动比对并生成结果文件，推给渠道或落库
     */
    public abstract void processConfirm(ReconFileNotifyDTO request);

    /**
     * 处理支付流程 (对应 payment 阶段)
     */
    public abstract ApiResult<Void> processPayment(ReconPaymentNotifyDTO notify);

    /**
     * 处理核销流程 (对应 writeOff 阶段)
     * 默认实现：向 MQ 投递异步消息
     */
    public void processWriteOff(String reconNo) {
        log.info("【对账处理器】发起异步核销: reconNo={}", reconNo);
        com.aipro.chnl.common.dto.mq.ReconWriteOffMessage message =
            com.aipro.chnl.common.dto.mq.ReconWriteOffMessage.builder()
                .reconNo(reconNo)
                .chlCode(getReconChannel().getCode())
                .reconScene(getReconScene().getCode())
                .operator("system")
                .remark("系统触发核销逻辑")
                .build();
        reconWriteOffProducer.sendWriteOffMessage(message);
    }

    /**
     * 处理状态查询流程
     */
    public abstract ApiResult<ReconStatusResultDTO> processStatusQuery(ReconStatusQueryDTO request);
}
