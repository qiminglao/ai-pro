package com.aipro.chnl.service.strategy.writeOff;

/**
 * 核销执行策略
 */
public interface WriteOffExecutor {

    /**
     * 执行核销
     * @param reconNo        对账编号
     * @param confirmBatchId 确认批次号
     */
    void execute(String reconNo, String confirmBatchId);
}
