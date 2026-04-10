package com.atyranski.trading.infrastructure.input.web.security.api;

import com.atyranski.trading.infrastructure.input.web.model.security.ApiKeyAuthentication;
import com.atyranski.trading.infrastructure.input.web.property.WebSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationProvider implements AuthenticationProvider {

    private final WebSecurityProperties webSecurityProperties;

    @Override
    @Nullable
    public Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
        final String issuedApiKey = (String) authentication.getCredentials();
        final String appApiKey = webSecurityProperties.getApiKey();

        if (Objects.equals(appApiKey, issuedApiKey)) {
            authentication.setAuthenticated(true);
        } else {
            throw new BadCredentialsException("Invalid API key.");
        }

        return authentication;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(ApiKeyAuthentication.class);
    }
}
