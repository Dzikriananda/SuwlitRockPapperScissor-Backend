package com.dzikriananda.suwlitrockpaperscissors.config;


import com.dzikriananda.suwlitrockpaperscissors.util.StringHelper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Collections;

@Configuration
public class ApplicationConfiguration {
    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JwtAuthenticationFilter createJwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    StringHelper createStringHelper() {return new StringHelper();}

    @Autowired
    CustomProperties customProperties;

    @Bean
    GoogleIdTokenVerifier createGoogleIdTokenVerifier(){
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(customProperties.getGoogleApiKey()))
                .build();
        return verifier;
    }

}
