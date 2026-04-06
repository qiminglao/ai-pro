package com.aipro.chnl.service.service.impl;

import com.aipro.chnl.common.enums.AuditActionEnum;
import com.aipro.chnl.service.entity.ReconAuditLogEntity;
import com.aipro.chnl.service.mapper.ReconAuditLogMapper;
import com.aipro.chnl.service.service.ReconAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconAuditServiceImpl implements ReconAuditService {

    private final ReconAuditLogMapper auditLogMapper;

    @Override
    public void logAction(String reconNo, String batchId, String targetTable, Long targetId,
                          AuditActionEnum action, String beforeState, String afterState,
                          String operator, String remark) {
        ReconAuditLogEntity logEntity = new ReconAuditLogEntity();
        logEntity.setReconNo(reconNo);
        logEntity.setBatchId(batchId);
        logEntity.setTargetTable(targetTable);
        logEntity.setTargetId(targetId);
        logEntity.setAction(action.getCode());
        logEntity.setBeforeState(beforeState);
        logEntity.setAfterState(afterState);
        logEntity.setOperator(operator);
        logEntity.setRemark(remark);
        logEntity.setCreateTm(LocalDateTime.now());
        
        auditLogMapper.insert(logEntity);
    }
}
