package com.aipro.chnl.service.adapter;

import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.tc.TcConfirmNotifyRequest;
import com.aipro.chnl.common.enums.FileTypeEnum;
import com.aipro.chnl.common.enums.NotifyTypeEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.service.processor.ReconProcessorRegistry;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class TongchengChannelAdapterTest {

    @InjectMocks
    private TongchengChannelAdapter adapter;

    @Mock
    private ReconProcessorRegistry registry;

    @Test
    public void testConvertToConfirmNotify() {
        TcConfirmNotifyRequest tcReq = new TcConfirmNotifyRequest();
        tcReq.setBillingDate("20260310");
        tcReq.setBillingStartTime("20260309000000");
        tcReq.setBillingEndTime("20260310000000");
        tcReq.setMatchFile("/write/tc_policy_mp2321_20260309_match.csv");
        tcReq.setMatchCount(99);

        ReconFileNotifyDTO dto = adapter.convertToConfirmNotify(tcReq);

        Assert.assertEquals("tc", dto.getChlCode());
        Assert.assertEquals(NotifyTypeEnum.CONFIRM.getCode(), dto.getNotifyType());
        Assert.assertEquals(ReconSceneEnum.NETTING.getCode(), dto.getReconScene());
        Assert.assertEquals("20260310", dto.getReconDate());
        
        Assert.assertEquals(1, dto.getFiles().size());
        ReconFileNotifyDTO.FileItem fileItem = dto.getFiles().get(0);
        Assert.assertEquals("tc_policy_mp2321_20260309_match.csv", fileItem.getFileName());
        Assert.assertEquals(FileTypeEnum.MATCH.getCode(), fileItem.getFileType());
        Assert.assertEquals(Integer.valueOf(99), fileItem.getRecordCount());
    }
}
