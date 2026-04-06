package com.aipro.chnl.service.job;

import com.aipro.chnl.service.processor.AbstractReconProcessor;
import com.aipro.chnl.service.processor.ReconProcessorRegistry;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 对账业务定时任务处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReconJobHandler {

    private final ReconProcessorRegistry processorRegistry;

    /**
     * 保司发起的日终生成对账单任务
     * （根据 XXL-job 填入的参数：chlCode, reconScene）来路由给相应的 Processor processSubmit
     */
    @XxlJob("insurerInitReconJob")
    public void insurerInitReconJob() throws Exception {
        String param = XxlJobHelper.getJobParam();
        log.info("触发[保司发起对账]定时任务，参数: {}", param);
        
        try {
            // 参数假定为 "tc,netting" 格式传入
            if (param == null || !param.contains(",")) {
                XxlJobHelper.log("参数错误，需要以逗号分隔: chlCode,reconScene");
                XxlJobHelper.handleFail();
                return;
            }
            String[] split = param.split(",");
            String chlCode = split[0].trim();
            String sceneCode = split[1].trim();

            AbstractReconProcessor processor = processorRegistry.getProcessor(chlCode, sceneCode);

            // 在定时任务触发下，我们主动调用 processSubmit 开启对账生命周期
            // 由于我们是保司发起方，此时不需要携带外部的 API request
            processor.processSubmit(null);
            
            XxlJobHelper.handleSuccess("成功完成任务");
        } catch (Exception e) {
            log.error("执行定时任务失败: {}", e.getMessage(), e);
            XxlJobHelper.log("执行失败: " + e.getMessage());
            XxlJobHelper.handleFail();
        }
    }
}
