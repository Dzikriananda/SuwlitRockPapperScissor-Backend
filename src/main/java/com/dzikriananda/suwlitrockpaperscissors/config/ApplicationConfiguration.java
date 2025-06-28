package com.dzikriananda.suwlitrockpaperscissors.config;


import com.dzikriananda.suwlitrockpaperscissors.util.StringHelper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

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

}
