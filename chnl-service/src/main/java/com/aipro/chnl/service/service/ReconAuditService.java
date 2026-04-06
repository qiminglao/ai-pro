package com.aipro.chnl.service.service;

import com.aipro.chnl.common.enums.AuditActionEnum;

/**
 * 审计日志服务
 */
public interface ReconAuditService {

    /**
     * 记录审计日志
     *
     * @param reconNo      对账编号 (必填)
     * @param batchId      批次号 (选填)
     * @param targetTable  操作目标表 (必填)
     * @param targetId     操作目标记录ID (选填)
     * @param action       操作类型 (必填)
     * @param beforeState  变更前状态 (选填)
     * @param afterState   变更后状态 (选填)
     * @param operator     操作人 (必填)
     * @param remark       备注 (选填)
     */
    void logAction(String reconNo, String batchId, String targetTable, Long targetId,
                   AuditActionEnum action, String beforeState, String afterState,
                   String operator, String remark);
}
