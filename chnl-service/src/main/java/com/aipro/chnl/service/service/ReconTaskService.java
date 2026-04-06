package com.aipro.chnl.service.service;

import com.aipro.chnl.common.enums.ReconStateEnum;

/**
 * 任务管理服务
 */
public interface ReconTaskService {

    /**
     * 保存对账任务（初始创建）
     */
    void saveTask(com.aipro.chnl.service.entity.ReconTaskEntity entity);

    /**
     * 状态机迁移（含合法性校验与审计日志记录）
     */
    void updateTaskState(String reconNo, ReconStateEnum targetState, String operator, String remark);
}
