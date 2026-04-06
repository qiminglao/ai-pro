package com.aipro.chnl.service.mq;

import com.aipro.chnl.common.constant.ReconMqConstants;
import com.aipro.chnl.common.dto.mq.ReconWriteOffMessage;
import com.aipro.chnl.common.enums.ReconStateEnum;
import com.aipro.chnl.service.service.ReconTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 异步核销消息消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReconWriteOffConsumer {

    private final ReconTaskService reconTaskService;

    /**
     * 监听并执行异步核销逻辑
     */
    @RabbitListener(queues = ReconMqConstants.RECON_WRITEOFF_QUEUE)
    public void onMessage(ReconWriteOffMessage message) {
        log.info("【异步核销】监听到核销消息: {}", message);
        
        try {
            // 1. 业务审计逻辑 (Mock: 此处可调用财务凭证接口等)
            log.info("【异步核销】正在与财务系统同步凭证: reconNo={}", message.getReconNo());
            
            // 模拟业务耗时
            // Thread.sleep(1000);

            // 2. 更新任务状态为已完成 (WRITE_OFF -> COMPLETED)
            reconTaskService.updateTaskState(
                message.getReconNo(), 
                ReconStateEnum.COMPLETED, 
                message.getOperator(), 
                message.getRemark() + " | MQ异步核销完成"
            );
            
            log.info("【异步核销】任务状态更新成功: reconNo={}", message.getReconNo());
            
        } catch (Exception e) {
            log.error("【异步核销】业务处理异常: reconNo={}", message.getReconNo(), e);
            // 此处可抛出异常以利于 RabbitMQ 重试或死信处理
            throw new RuntimeException("核销业务执行失败", e);
        }
    }
}
