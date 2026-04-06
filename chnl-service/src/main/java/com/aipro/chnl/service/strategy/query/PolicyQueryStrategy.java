package com.aipro.chnl.service.strategy.query;

import com.aipro.chnl.service.entity.ReconSubmitDetailEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投退保清单查询策略
 */
public interface PolicyQueryStrategy {

    /**
     * 查询指定账期内的投退保清单
     * @param chlCodes 渠道编码列表（一个逻辑渠道可能包含多个编码）
     * @param startTm  账期开始(含)
     * @param endTm    账期结束(不含)
     * @return 投退保明细列表
     */
    List<ReconSubmitDetailEntity> query(List<String> chlCodes, LocalDateTime startTm, LocalDateTime endTm);
}
