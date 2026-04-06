package com.aipro.chnl.service.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * XXL-Job 核心配置
 * 依赖 xxl.job.admin.addresses 属性触发开启
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "xxl.job.admin", name = "addresses")
public class XxlJobConfig {

    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.executor.appname:chnl-service}")
    private String appname;

    @Value("${xxl.job.executor.port:9999}")
    private int port;

    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        log.info("=============== 初始化 XXL-JOB 执行器 ===============");
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(adminAddresses);
        executor.setAppname(appname);
        executor.setPort(port);
        // 可选配置：日志位置、保留天数等
        return executor;
    }
}
