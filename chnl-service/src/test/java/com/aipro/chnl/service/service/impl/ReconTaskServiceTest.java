package com.aipro.chnl.service.service.impl;

import com.aipro.chnl.common.enums.AuditActionEnum;
import com.aipro.chnl.common.enums.ReconStateEnum;
import com.aipro.chnl.common.exception.BizException;
import com.aipro.chnl.service.entity.ReconTaskEntity;
import com.aipro.chnl.service.mapper.ReconTaskMapper;
import com.aipro.chnl.service.service.ReconAuditService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ReconTaskServiceTest {

    @InjectMocks
    private ReconTaskServiceImpl reconTaskService;

    @Mock
    private ReconTaskMapper reconTaskMapper;

    @Mock
    private ReconAuditService reconAuditService;

    @Before
    public void setUp() {
        reconTaskService.initTransitions();
    }

    @Test
    public void testUpdateTaskState_Success() {
        String reconNo = "TC-20260310-001";
        ReconTaskEntity task = new ReconTaskEntity();
        task.setId(1L);
        task.setReconNo(reconNo);
        task.setReconState(ReconStateEnum.SUBMIT.getCode());

        when(reconTaskMapper.selectOne(any())).thenReturn(task);
        when(reconTaskMapper.updateById(any(ReconTaskEntity.class))).thenReturn(1);

        // submit -> confirm 是合法的
        reconTaskService.updateTaskState(reconNo, ReconStateEnum.CONFIRM, "system", "test transitions");

        verify(reconTaskMapper, times(1)).updateById(task);
        verify(reconAuditService, times(1)).logAction(
                eq(reconNo), eq(null), eq("recon_task"), eq(1L),
                eq(AuditActionEnum.STATE_CHANGE),
                eq(ReconStateEnum.SUBMIT.getCode()), eq(ReconStateEnum.CONFIRM.getCode()),
                eq("system"), eq("test transitions")
        );
        Assert.assertEquals(ReconStateEnum.CONFIRM.getCode(), task.getReconState());
    }

    @Test(expected = BizException.class)
    public void testUpdateTaskState_InvalidTransition() {
        String reconNo = "TC-20260310-002";
        ReconTaskEntity task = new ReconTaskEntity();
        task.setId(2L);
        task.setReconNo(reconNo);
        task.setReconState(ReconStateEnum.SUBMIT.getCode());

        when(reconTaskMapper.selectOne(any())).thenReturn(task);

        // submit -> payment 是非法的
        reconTaskService.updateTaskState(reconNo, ReconStateEnum.PAYMENT, "system", "invalid");
    }
}
