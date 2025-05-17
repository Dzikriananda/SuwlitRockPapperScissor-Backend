package com.dzikriananda.multimatic_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class RedisConnectionLogger {

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private int redisPort;

    @PostConstruct
    public void logRedisConnection() {
        System.out.println("🔌 Redis connecting to: " + redisHost + ":" + redisPort);
    }
}