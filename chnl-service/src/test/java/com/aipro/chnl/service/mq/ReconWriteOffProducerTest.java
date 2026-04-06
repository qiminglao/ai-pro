package com.aipro.chnl.service.mq;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.constant.ReconMqConstants;
import com.aipro.chnl.common.dto.mq.ReconWriteOffMessage;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * 异步核销生产者单元测试
 */
@ExtendWith(MockitoExtension.class)
public class ReconWriteOffProducerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ReconWriteOffProducer reconWriteOffProducer;

    private ReconWriteOffMessage testMessage;

    @BeforeEach
    public void setUp() {
        testMessage = ReconWriteOffMessage.builder()
                .reconNo("TEST-20260406")
                .chlCode(ChannelConstants.BYTE)
                .reconScene(ReconSceneEnum.NETTING.getCode())
                .operator("admin")
                .remark("UT 测试")
                .build();
    }

    @Test
    public void testSendWriteOffMessage() {
        // 执行发送
        reconWriteOffProducer.sendWriteOffMessage(testMessage);

        // 验证 RabbitTemplate 是否被正确调用
        verify(rabbitTemplate).convertAndSend(
                eq(ReconMqConstants.RECON_WRITEOFF_EXCHANGE),
                eq(ReconMqConstants.RECON_WRITEOFF_ROUTING_KEY),
                eq(testMessage)
        );
    }
}
