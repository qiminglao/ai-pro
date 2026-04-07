package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.enums.ErrorCodeEnum;
import com.aipro.chnl.common.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对账处理器注册中心，支持基于渠道和场景的路由
 */
@Component
public class ReconProcessorRegistry {

    // 格式: chlCode -> (sceneCode -> Processor)
    private final Map<String, Map<String, AbstractReconProcessor>> registry = new HashMap<>();

    @Autowired
    public ReconProcessorRegistry(List<AbstractReconProcessor> processors) {
        for (AbstractReconProcessor processor : processors) {
            registry.computeIfAbsent(processor.getReconChannel().getCode(), k -> new HashMap<>())
                    .put(processor.getReconScene().getCode(), processor);
        }
    }

    /**
     * 获取对应渠道和场景的处理器
     */
    public AbstractReconProcessor getProcessor(String chlCode, String reconScene) {
        Map<String, AbstractReconProcessor> sceneMap = registry.get(chlCode);
        if (sceneMap == null) {
            throw new BizException(ErrorCodeEnum.CHANNEL_NOT_FOUND.getCode(),
                    "渠道不支持对账功能或暂未配置处理器: " + chlCode);
        }
        AbstractReconProcessor processor = sceneMap.get(reconScene);
        if (processor == null) {
            throw new BizException(ErrorCodeEnum.CHANNEL_NOT_FOUND.getCode(),
                    String.format("渠道[%s]未配置场景[%s]的处理器", chlCode, reconScene));
        }
        return processor;
    }
}
