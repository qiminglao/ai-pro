package com.aipro.chnl.service.strategy.writeOff.impl;

import com.aipro.chnl.service.strategy.writeOff.WriteOffExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 空核销实现（预留）
 */
@Slf4j
@Component
public class NoopWriteOffExecutor implements WriteOffExecutor {

    @Override
    public void execute(String reconNo, String confirmBatchId) {
        log.info("执行核销 [占位], reconNo={}, batchId={}", reconNo, confirmBatchId);
    }
}
