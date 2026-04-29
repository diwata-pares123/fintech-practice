package com.rey.wallet.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String PAYMENT_SETTLED_QUEUE = "payment.settled.queue";

    // 1. Create the Queue automatically if it doesn't exist
    @Bean
    public Queue paymentSettledQueue() {
        return new Queue(PAYMENT_SETTLED_QUEUE, true);
    }

    // 2. Tell RabbitMQ to expect and translate JSON
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}