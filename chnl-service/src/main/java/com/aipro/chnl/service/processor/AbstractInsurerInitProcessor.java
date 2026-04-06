package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.enums.ReconModeEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 保司发起模式的处理器基类
 * 规范：保司需主动生成对账单提供给保代，在此抽象类中实现此类生命周期调度。
 */
@Slf4j
public abstract class AbstractInsurerInitProcessor extends AbstractReconProcessor {

    @Override
    public String getReconMode() {
        return ReconModeEnum.INSURER_INIT.getCode();
    }

    // 后续在第三阶段完善具体的生命周期调度骨架：
    // 如 processSubmit 中如何生成账单并推送给渠道的通用逻辑。
}
