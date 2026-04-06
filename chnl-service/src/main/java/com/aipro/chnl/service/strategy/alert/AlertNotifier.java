package com.aipro.chnl.service.strategy.alert;

/**
 * 告警通知策略
 */
public interface AlertNotifier {

    /**
     * 发送告警通知
     * @param reconNo 对账编号
     * @param batchId 批次号 (可为空)
     * @param message 告警内容
     */
    void notify(String reconNo, String batchId, String message);
}
