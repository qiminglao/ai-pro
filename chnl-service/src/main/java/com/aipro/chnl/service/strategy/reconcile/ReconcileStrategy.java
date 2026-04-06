package com.aipro.chnl.service.strategy.reconcile;

import com.aipro.chnl.service.entity.ReconConfirmDetailEntity;
import com.aipro.chnl.service.entity.ReconSubmitDetailEntity;

import java.util.List;

/**
 * 保司侧比对策略（保代发起模式）
 */
public interface ReconcileStrategy {

    /**
     * 对比保代提交数据与保司内部数据
     * @param submitDetails 保代提交的明细列表
     * @return 确认结果列表（含 confirm_status）
     */
    List<ReconConfirmDetailEntity> reconcile(List<ReconSubmitDetailEntity> submitDetails);
}
