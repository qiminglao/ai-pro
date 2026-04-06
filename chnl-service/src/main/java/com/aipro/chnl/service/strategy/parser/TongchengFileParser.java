package com.aipro.chnl.service.strategy.parser;

import com.aipro.chnl.service.entity.ReconSubmitDetailEntity;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;

/**
 * 同程定制文件解析器
 */
@Component
public class TongchengFileParser implements ReconFileParser {

    @Override
    public List<ReconSubmitDetailEntity> parse(InputStream inputStream, Charset charset) {
        // 具体 CSV 解析后续在此完善
        throw new UnsupportedOperationException("同程 CSV 解析尚未实现");
    }

    @Override
    public List<String> expectedHeaders() {
        // 同程需要的 CSV 头定义
        return Arrays.asList("chl_order_no", "ply_no", "ply_status", "premium", "pro_tm", "plan");
    }
}
