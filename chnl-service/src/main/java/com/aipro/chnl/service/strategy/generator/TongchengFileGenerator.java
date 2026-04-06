package com.aipro.chnl.service.strategy.generator;

import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;

/**
 * 同程定制文件生成器
 */
@Component
public class TongchengFileGenerator implements ReconFileGenerator {

    @Override
    public void generate(List<?> details, OutputStream outputStream, Charset charset) {
        // 具体的生成随后实现
        throw new UnsupportedOperationException("同程 CSV 生成尚未实现");
    }

    @Override
    public List<String> headers() {
        return Arrays.asList("chl_order_no", "ply_no", "ply_status", "premium", "pro_tm", "plan");
    }
}
