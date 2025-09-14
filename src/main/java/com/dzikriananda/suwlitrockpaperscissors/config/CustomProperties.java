package com.dzikriananda.suwlitrockpaperscissors.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@PropertySource("classpath:secrets.properties") // <-- load custom file
public class CustomProperties {

    @Value("${googleApiKey}")
    private String googleApiKey;


    public String getGoogleApiKey() {
        System.out.println("API Key: " + googleApiKey);
        return googleApiKey;
    }
}