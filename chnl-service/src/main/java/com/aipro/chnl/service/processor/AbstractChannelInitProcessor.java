package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.enums.ReconModeEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 渠道发起模式的处理器基类
 * 规范：渠道方生成对账单，保司负责接收、解析、轧差和确认，在此抽象类中实现此类生命周期调度。
 */
@Slf4j
public abstract class AbstractChannelInitProcessor extends AbstractReconProcessor {

    @Override
    public String getReconMode() {
        return ReconModeEnum.CHANNEL_INIT.getCode();
    }

    // 后续完善具体的生命周期调度骨架：
    // 如 processSubmit 中如何接收并解析渠道文件。
}
