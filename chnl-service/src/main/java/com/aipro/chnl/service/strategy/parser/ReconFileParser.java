package com.aipro.chnl.service.strategy.parser;

import com.aipro.chnl.common.exception.BizException;
import com.aipro.chnl.service.entity.ReconSubmitDetailEntity;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;

/**
 * 文件解析器策略
 */
public interface ReconFileParser {

    /**
     * 解析 CSV 文件内容为标准明细模型列表
     * @param inputStream 文件输入流
     * @param charset     编码
     * @return 解析后的明细列表
     * @throws BizException 解析失败时抛出
     */
    List<ReconSubmitDetailEntity> parse(InputStream inputStream, Charset charset);

    /** 该解析器支持的分隔符，默认逗号 */
    default char delimiter() {
        return ',';
    }

    /** 文件是否有表头行，默认 true */
    default boolean hasHeader() {
        return true;
    }

    /** 表头列名列表（用于校验文件格式） */
    List<String> expectedHeaders();
}
