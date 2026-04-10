package com.atyranski.trading.infrastructure.input.web.config;

import com.atyranski.trading.infrastructure.input.web.security.api.ApiKeyAuthenticationFilter;
import com.atyranski.trading.infrastructure.input.web.security.api.ApiKeyAuthenticationProvider;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.Collections;

@Lazy(false)
@Configuration
public class ApiSecurityConfig {

    private static final String[] API_ENDPOINTS = {
            "/api/**"
    };

    @Bean
    @Order(3)
    SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            ApiKeyAuthenticationFilter apiKeyAuthFilter,
            AuthenticationManager apiKeyAuthManager
    ) {
        return http
                .securityMatcher(API_ENDPOINTS)
                .authorizeHttpRequests(registry ->
                        registry.requestMatchers(API_ENDPOINTS).authenticated())
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationManager(apiKeyAuthManager)
                .addFilterBefore(apiKeyAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    AuthenticationManager apiKeyAuthManager(
            ApiKeyAuthenticationProvider apiKeyAuthProvider
    ) {
        return new ProviderManager(Collections.singletonList(apiKeyAuthProvider));
    }

    @Bean
    ApiKeyAuthenticationFilter apiKeyAuthFilter(
            AuthenticationManager apiKeyAuthManager
    ) {
        final String apiPath = "/api/**";
        final ApiKeyAuthenticationFilter filter = new ApiKeyAuthenticationFilter(
                PathPatternRequestMatcher.withDefaults().matcher(apiPath)
        );

        filter.setAuthenticationManager(apiKeyAuthManager);
        filter.setAuthenticationSuccessHandler(
                (request, response, authentication) -> {});
        filter.setAuthenticationFailureHandler(
                (request, response, exception) ->
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
        );

        return filter;
    }

}
