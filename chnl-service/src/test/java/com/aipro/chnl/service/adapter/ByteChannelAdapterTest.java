package com.aipro.chnl.service.adapter;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.enums.FileTypeEnum;
import com.aipro.chnl.common.enums.NotifyTypeEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.processor.AbstractReconProcessor;
import com.aipro.chnl.service.processor.ReconProcessorRegistry;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ByteChannelAdapterTest {

    @InjectMocks
    private ByteChannelAdapter byteChannelAdapter;

    @Mock
    private ReconProcessorRegistry processorRegistry;

    @Mock
    private AbstractReconProcessor mockProcessor;

    @Before
    public void setUp() {
        when(processorRegistry.getProcessor(eq(ChannelConstants.BYTE), any())).thenReturn(mockProcessor);
    }

    @Test
    public void testHandleFileNotify_Success() {
        // 使用重构后的通用 DTO
        ReconFileNotifyDTO request = new ReconFileNotifyDTO();
        request.setChlCode(ChannelConstants.BYTE);
        request.setReconNo("BYTE-20260406");
        request.setReconDate("20260406");
        request.setReconScene(ReconSceneEnum.NETTING.getCode());
        request.setNotifyType(NotifyTypeEnum.SUBMIT.getCode());
        
        ReconFileNotifyDTO.FileItem file = new ReconFileNotifyDTO.FileItem();
        file.setFilePath("https://file.byte-dance.com/xxx");
        file.setFileType(FileTypeEnum.SUBMIT.getCode());
        request.setFiles(Collections.singletonList(file));

        ApiResult<Void> result = byteChannelAdapter.handleFileNotify(request);

        verify(processorRegistry).getProcessor(eq(ChannelConstants.BYTE), any());
        verify(mockProcessor).processSubmit(any(ReconFileNotifyDTO.class));
    }
}
