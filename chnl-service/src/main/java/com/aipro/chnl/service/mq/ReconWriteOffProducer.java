package com.aipro.chnl.service.mq;

import com.aipro.chnl.common.constant.ReconMqConstants;
import com.aipro.chnl.common.dto.mq.ReconWriteOffMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 异步核销消息生产者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReconWriteOffProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送异步核销消息至 RabbitMQ
     */
    public void sendWriteOffMessage(ReconWriteOffMessage message) {
        log.info("向 MQ 发送异步核销请求: {}", message);
        try {
            rabbitTemplate.convertAndSend(
                ReconMqConstants.RECON_WRITEOFF_EXCHANGE,
                ReconMqConstants.RECON_WRITEOFF_ROUTING_KEY,
                message
            );
        } catch (Exception e) {
            log.error("发送异步核销消息失败: {}", message, e);
            // 此处可根据业务需求，捕获 MQ 异常并选择记录日志、重试或入库重发
        }
    }
}
