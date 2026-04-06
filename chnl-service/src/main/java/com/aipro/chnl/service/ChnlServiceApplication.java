package com.aipro.chnl.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 渠道对账结算系统启动类
 */
@SpringBootApplication(scanBasePackages = "com.aipro.chnl")
public class ChnlServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChnlServiceApplication.class, args);
    }
}
