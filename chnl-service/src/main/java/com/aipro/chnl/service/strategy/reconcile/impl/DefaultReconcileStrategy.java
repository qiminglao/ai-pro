package com.aipro.chnl.service.strategy.reconcile.impl;

import com.aipro.chnl.service.entity.ReconConfirmDetailEntity;
import com.aipro.chnl.service.entity.ReconSubmitDetailEntity;
import com.aipro.chnl.service.strategy.reconcile.ReconcileStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 默认保司比对逻辑（占位实现）
 */
@Component
public class DefaultReconcileStrategy implements ReconcileStrategy {

    @Override
    public List<ReconConfirmDetailEntity> reconcile(List<ReconSubmitDetailEntity> submitDetails) {
        throw new UnsupportedOperationException("默认比对逻辑待实现");
    }
}
