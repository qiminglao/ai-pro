package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.exception.BizException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ReconProcessorRegistryTest {

    @Mock
    private AbstractReconProcessor mockProcessor;

    @Test
    public void testRegistryInitializationAndRetrieval() {
        when(mockProcessor.getReconChannel()).thenReturn(ReconChannelEnum.TONGCHENG);
        when(mockProcessor.getReconScene()).thenReturn(ReconSceneEnum.PREMIUM);

        ReconProcessorRegistry registry = new ReconProcessorRegistry(Collections.singletonList(mockProcessor));

        AbstractReconProcessor retrieved = registry.getProcessor(ReconChannelEnum.TONGCHENG.getCode(), ReconSceneEnum.PREMIUM.getCode());
        Assert.assertNotNull(retrieved);
        Assert.assertEquals(ReconChannelEnum.TONGCHENG, retrieved.getReconChannel());
    }

    @Test(expected = BizException.class)
    public void testRegistryRetrieval_NotFound() {
        when(mockProcessor.getReconChannel()).thenReturn(ReconChannelEnum.TONGCHENG);
        when(mockProcessor.getReconScene()).thenReturn(ReconSceneEnum.NETTING);

        ReconProcessorRegistry registry = new ReconProcessorRegistry(Collections.singletonList(mockProcessor));

        // 如果调用不存在的渠道
        registry.getProcessor("wechat", ReconSceneEnum.NETTING.getCode());
    }
}
