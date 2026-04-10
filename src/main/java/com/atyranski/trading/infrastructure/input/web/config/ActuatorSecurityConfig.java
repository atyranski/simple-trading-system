package com.atyranski.trading.infrastructure.input.web.config;

import com.atyranski.trading.domain.model.permission.actuator.ActuatorPermission;
import com.atyranski.trading.domain.model.permission.actuator.ActuatorRole;
import com.atyranski.trading.domain.util.PermissionUtils;
import com.atyranski.trading.infrastructure.input.web.property.WebSecurityProperties;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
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
public class ActuatorSecurityConfig {

    @Bean
    @Order(1)
    SecurityFilterChain actuatorSecurityFilterChain(
            HttpSecurity http,
            AuthenticationManager actuatorAuthManager
    ) {
        return http
                .securityMatcher(EndpointRequest.toAnyEndpoint())
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers("/actuator/health/**")
                            .hasRole(ActuatorPermission.HEALTH.getId());
                    registry.requestMatchers("/actuator/info/**")
                            .hasRole(ActuatorPermission.INFO.getId());
                    registry.requestMatchers("/actuator/prometheus/**")
                            .hasRole(ActuatorPermission.PROMETHEUS.getId());
                })
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationManager(actuatorAuthManager)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    AuthenticationManager actuatorAuthManager(
            WebSecurityProperties securityProperties,
            PasswordEncoder passwordEncoder
    ) {
        final String username = securityProperties.getActuator().getUsername();
        final String password = securityProperties.getActuator().getPassword();
        final UserDetailsManager actuatorUserManager = new InMemoryUserDetailsManager(
                User.withUsername(username)
                        .password(passwordEncoder.encode(password))
                        .roles(PermissionUtils.toRoleArray(ActuatorRole.VIEWER.getPermissions()))
                        .build()
        );

        final DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(actuatorUserManager);
        authProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(Collections.singletonList(authProvider));
    }

}
