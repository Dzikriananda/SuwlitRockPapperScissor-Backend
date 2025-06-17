package com.dzikriananda.multimatic_backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import static org.springframework.security.config.Customizer.withDefaults;


@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String[] AUTH_WHITELIST = {
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/api/public/**",
            "/api/public/authenticate",
            "/actuator/**",        // Ensure Actuator endpoints are whitelisted
            "/api/actuator/**",
            "/swagger-ui/**",
            "api/auth/**",
            "api/v3/api-docs/**",
            "/api/ws-game/**",
            "/api/ws-game",
            "/ws-game"

    };

    @Autowired CorsConfig corsConfig;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf()
                .disable() // Disable CSRF protection (not recommended for production)
//                .authorizeHttpRequests(authorize -> authorize
//                        .requestMatchers(AUTH_WHITELIST).permitAll() // Allow all requests to /auth/**
//                        .anyRequest().authenticated() // Require authentication for all other requests
//                )
//
//                .authorizeHttpRequests(authorize -> authorize
//                        .requestMatchers(AUTH_WHITELIST).permitAll()
//                        .anyRequest().authenticated() // Require authentication for all other requests
//                )
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().permitAll()// Require authentication for all other requests
                )
                .cors(c -> c.configurationSource(corsConfig))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); // Add the filter
        return http.build();
    }

}
