package com.aipro.chnl.service.strategy.alert.impl;

import com.aipro.chnl.service.strategy.alert.AlertNotifier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 默认日志告警实现
 */
@Slf4j
@Component
public class LogAlertNotifier implements AlertNotifier {

    @Override
    public void notify(String reconNo, String batchId, String message) {
        log.warn("对账告警 | reconNo={} | batchId={} | message={}", reconNo, batchId, message);
    }
}
