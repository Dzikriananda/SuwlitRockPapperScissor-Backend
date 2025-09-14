package com.dzikriananda.suwlitrockpaperscissors.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
public class PostStartedLogger {

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private int redisPort;

    @Value("${spring.datasource.url}")
    private String dbUrl;



    @PostConstruct
    public void logConnection() {
        System.out.println("🔌 PostgreSQL connecting to: " + dbUrl);
        System.out.println("🔌 Redis connecting to: " + redisHost + ":" + redisPort);
    }
}