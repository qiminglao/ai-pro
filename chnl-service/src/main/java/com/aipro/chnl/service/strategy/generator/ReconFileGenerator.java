package com.aipro.chnl.service.strategy.generator;

import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.List;

/**
 * 文件生成器策略
 */
public interface ReconFileGenerator {

    /**
     * 将标准明细列表生成为 CSV 文件内容
     * @param details      明细数据
     * @param outputStream 输出流
     * @param charset      编码
     */
    void generate(List<?> details, OutputStream outputStream, Charset charset);

    default char delimiter() {
        return ',';
    }

    /** CSV 表头列名列表 */
    List<String> headers();
}
