package com.rey.payment.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync // W1: M1 Async Execution
@EnableRetry // W1: M4 Retry Strategy
public class AppConfig {
    
    // W2: M1 - Define where we will publish our Payment Events
    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange("payment.exchange");
    }
}