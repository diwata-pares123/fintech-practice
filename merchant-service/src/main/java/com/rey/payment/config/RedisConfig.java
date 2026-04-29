package com.rey.payment.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching // Eto ang switch para gumana ang M1 & M3!
public class RedisConfig {
    // Spring Boot auto-configures the connection to localhost:6379
}