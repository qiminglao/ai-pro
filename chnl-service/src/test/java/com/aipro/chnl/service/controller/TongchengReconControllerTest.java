package com.aipro.chnl.service.controller;

import com.aipro.chnl.common.dto.tc.TcConfirmNotifyRequest;
import com.aipro.chnl.common.dto.tc.TcPaymentNotifyRequest;
import com.aipro.chnl.service.adapter.TongchengChannelAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
public class TongchengReconControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TongchengChannelAdapter tongchengChannelAdapter;

    @InjectMocks
    private TongchengReconController tongchengReconController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(tongchengReconController).build();
    }

    @Test
    public void testConfirmNotify() throws Exception {
        TcConfirmNotifyRequest request = TcConfirmNotifyRequest.builder()
                .billingDate("20231010")
                .billingStartTime("20231010000000")
                .billingEndTime("20231010235959")
                .matchCount(100)
                .build();

        mockMvc.perform(post("/v1/tc/recon/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    public void testPaymentNotify() throws Exception {
        TcPaymentNotifyRequest request = new TcPaymentNotifyRequest();
        request.setPayTime("20231010153000");
        request.setSerialNumber("SN123456789");
        request.setPayAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/v1/tc/recon/payment")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
