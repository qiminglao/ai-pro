package com.aipro.chnl.service.config;

import com.aipro.chnl.common.constant.ReconMqConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 队列与交换机配置
 */
@Configuration
public class ReconMqConfig {

    /**
     * 定义核销队列
     */
    @Bean
    public Queue reconWriteOffQueue() {
        return new Queue(ReconMqConstants.RECON_WRITEOFF_QUEUE, true);
    }

    /**
     * 定义核销交换机 (Direct 模式)
     */
    @Bean
    public DirectExchange reconWriteOffExchange() {
        return new DirectExchange(ReconMqConstants.RECON_WRITEOFF_EXCHANGE);
    }

    /**
     * 绑定队列到交换机
     */
    @Bean
    public Binding bindingWriteOff() {
        return BindingBuilder.bind(reconWriteOffQueue())
                .to(reconWriteOffExchange())
                .with(ReconMqConstants.RECON_WRITEOFF_ROUTING_KEY);
    }

    /**
     * 配置消息转换器为 JSON
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
