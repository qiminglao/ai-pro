package com.aipro.chnl.service.mq;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.dto.mq.ReconWriteOffMessage;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.enums.ReconStateEnum;
import com.aipro.chnl.service.service.ReconTaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * 异步核销消费者单元测试
 */
@ExtendWith(MockitoExtension.class)
public class ReconWriteOffConsumerTest {

    @Mock
    private ReconTaskService reconTaskService;

    @InjectMocks
    private ReconWriteOffConsumer reconWriteOffConsumer;

    private ReconWriteOffMessage testMessage;

    @BeforeEach
    public void setUp() {
        testMessage = ReconWriteOffMessage.builder()
                .reconNo("TEST-20260406")
                .chlCode(ChannelConstants.BYTE)
                .reconScene(ReconSceneEnum.NETTING.getCode())
                .operator("admin")
                .remark("异步核销验证")
                .build();
    }

    @Test
    public void testOnMessage() {
        // 直接触发监听方法
        reconWriteOffConsumer.onMessage(testMessage);

        // 验证 ReconTaskService 是否被正确调用以更新状态为 COMPLETED
        verify(reconTaskService).updateTaskState(
                eq("TEST-20260406"),
                eq(ReconStateEnum.COMPLETED),
                eq("admin"),
                anyString()
        );
    }
}
