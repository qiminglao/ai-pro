package com.aipro.chnl.service.service.impl;

import com.aipro.chnl.common.enums.AuditActionEnum;
import com.aipro.chnl.common.enums.ErrorCodeEnum;
import com.aipro.chnl.common.enums.ReconStateEnum;
import com.aipro.chnl.common.exception.BizException;
import com.aipro.chnl.service.entity.ReconTaskEntity;
import com.aipro.chnl.service.mapper.ReconTaskMapper;
import com.aipro.chnl.service.service.ReconAuditService;
import com.aipro.chnl.service.service.ReconTaskService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconTaskServiceImpl implements ReconTaskService {

    private final ReconTaskMapper reconTaskMapper;
    private final ReconAuditService reconAuditService;

    // 合法状态转移表
    private final Map<ReconStateEnum, List<ReconStateEnum>> validTransitions = new HashMap<>();

    @PostConstruct
    public void initTransitions() {
        // 使用 OpenSpec 定义的合法状态转移
        validTransitions.put(ReconStateEnum.SUBMIT, Arrays.asList(ReconStateEnum.CONFIRM));
        validTransitions.put(ReconStateEnum.CONFIRM, Arrays.asList(
                ReconStateEnum.PAYMENT, ReconStateEnum.WRITE_OFF, ReconStateEnum.PAYMENT_PENDING));
        validTransitions.put(ReconStateEnum.PAYMENT, Arrays.asList(ReconStateEnum.WRITE_OFF));
        validTransitions.put(ReconStateEnum.PAYMENT_PENDING, Arrays.asList(
                ReconStateEnum.PAYMENT, ReconStateEnum.WRITE_OFF, ReconStateEnum.MANUAL_CLOSED));
        validTransitions.put(ReconStateEnum.WRITE_OFF, Arrays.asList(ReconStateEnum.COMPLETED));
        
        // 注意：任意状态到 MANUAL_CLOSED 是运维接口特权，这里暂不在通用转移表中校验，而是在特定场景豁免。
        // 为了保护骨架逻辑，这里通用转移方法依然要做收口
        for (ReconStateEnum state : ReconStateEnum.values()) {
            if (!validTransitions.containsKey(state)) {
                validTransitions.put(state, Arrays.asList(ReconStateEnum.MANUAL_CLOSED));
            } else {
                List<ReconStateEnum> list = new java.util.ArrayList<>(validTransitions.get(state));
                if (!list.contains(ReconStateEnum.MANUAL_CLOSED)) {
                    list.add(ReconStateEnum.MANUAL_CLOSED);
                    validTransitions.put(state, list);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTask(ReconTaskEntity entity) {
        // 校验是否已存在 (以 reconNo 作为业务唯一键)
        ReconTaskEntity existing = reconTaskMapper.selectOne(
                new LambdaQueryWrapper<ReconTaskEntity>().eq(ReconTaskEntity::getReconNo, entity.getReconNo())
        );
        if (existing == null) {
            reconTaskMapper.insert(entity);
            // 初始状态通常为 SUBMIT，这里可以记录初始审计日志
            reconAuditService.logAction(entity.getReconNo(), null, "recon_task", entity.getId(),
                    AuditActionEnum.STATE_CHANGE, "init", entity.getReconState(),
                    "system", "对账任务初始创建");
        } else {
            // 如果已存在且允许覆盖/增量更新，可以在此处理。目前保持幂等直接返回或抛异常。
            log.warn("对账任务已存在，跳过创建: {}", entity.getReconNo());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTaskState(String reconNo, ReconStateEnum targetState, String operator, String remark) {
        ReconTaskEntity task = reconTaskMapper.selectOne(
                new LambdaQueryWrapper<ReconTaskEntity>().eq(ReconTaskEntity::getReconNo, reconNo)
        );
        
        if (task == null) {
            throw new BizException(ErrorCodeEnum.RECON_NOT_FOUND.getCode(), ErrorCodeEnum.RECON_NOT_FOUND.getMessage());
        }

        ReconStateEnum currentState = ReconStateEnum.fromCode(task.getReconState());

        // 校验状态转移合法性
        List<ReconStateEnum> allowedTargets = validTransitions.get(currentState);
        if (allowedTargets == null || !allowedTargets.contains(targetState)) {
            throw new BizException(ErrorCodeEnum.STATE_INVALID.getCode(), 
                    String.format("不允许的状态流转: %s -> %s", currentState.getCode(), targetState.getCode()));
        }

        // 更新状态 (如果阶段三考虑到并发，可替换为乐观锁/行锁更新)
        task.setReconState(targetState.getCode());
        reconTaskMapper.updateById(task);

        // 记录审计日志
        reconAuditService.logAction(reconNo, null, "recon_task", task.getId(), 
                AuditActionEnum.STATE_CHANGE, currentState.getCode(), targetState.getCode(), 
                operator, remark);
    }
}
