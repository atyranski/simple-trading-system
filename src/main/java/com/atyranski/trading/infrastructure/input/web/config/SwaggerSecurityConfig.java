package com.atyranski.trading.infrastructure.input.web.config;

import com.atyranski.trading.domain.model.permission.swagger.SwaggerPermission;
import com.atyranski.trading.domain.model.permission.swagger.SwaggerRole;
import com.atyranski.trading.domain.util.PermissionUtils;
import com.atyranski.trading.infrastructure.input.web.property.WebSecurityProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collections;

@Lazy(false)
@Configuration
public class SwaggerSecurityConfig {

    private static final String[] SWAGGER_ENDPOINTS = {
            "/docs/swagger-ui/**",
            "/docs/swagger-ui.html",
            "/docs/v3/api-docs/**"
    };

    @Bean
    @Order(2)
    SecurityFilterChain swaggerSecurityFilterChain(
            HttpSecurity http,
            AuthenticationManager swaggerAuthManager
    ) {
        return http
                .securityMatcher(SWAGGER_ENDPOINTS)
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers(
                            "/docs/swagger-ui/**",
                                    "/docs/swagger-ui.html")
                            .hasRole(SwaggerPermission.UI.getId());
                    registry.requestMatchers("/docs/v3/api-docs/**")
                            .hasRole(SwaggerPermission.API_DOCS.getId());
                })
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationManager(swaggerAuthManager)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(Customizer.withDefaults())
                .build();
    }


    @Bean
    AuthenticationManager swaggerAuthManager(
            WebSecurityProperties securityProperties,
            PasswordEncoder passwordEncoder
    ) {
        final String username = securityProperties.getSwagger().getUsername();
        final String password = securityProperties.getSwagger().getPassword();
        final UserDetailsManager swaggerUserManager = new InMemoryUserDetailsManager(
                User.withUsername(username)
                        .password(passwordEncoder.encode(password))
                        .roles(PermissionUtils.toRoleArray(SwaggerRole.VIEWER.getPermissions()))
                        .build()
        );

        final DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(swaggerUserManager);
        authProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(Collections.singletonList(authProvider));
    }

}
