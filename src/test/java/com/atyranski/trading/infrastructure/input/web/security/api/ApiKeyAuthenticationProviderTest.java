package com.atyranski.trading.infrastructure.input.web.security.api;

import com.atyranski.trading.infrastructure.input.web.model.security.ApiKeyAuthentication;
import com.atyranski.trading.infrastructure.input.web.property.WebSecurityProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.AuthorityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiKeyAuthenticationProviderTest {

    private ApiKeyAuthenticationProvider provider;

    @BeforeEach
    void setUp() {
        var properties = new WebSecurityProperties();
        properties.setApiKey("api-key");
        provider = new ApiKeyAuthenticationProvider(properties);
    }

    // --- authenticate

    @Test
    void authenticate_validApiKey_returnsAuthenticatedToken() {
        var auth = new ApiKeyAuthentication("api-key", AuthorityUtils.NO_AUTHORITIES);

        var result = provider.authenticate(auth);

        assertThat(result).isNotNull();
        assertThat(result.isAuthenticated()).isTrue();
    }

    @Test
    void authenticate_invalidApiKey_throwsBadCredentialsException() {
        var auth = new ApiKeyAuthentication("wrong-key", AuthorityUtils.NO_AUTHORITIES);

        assertThatThrownBy(() -> provider.authenticate(auth))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("Invalid API key");
    }

    // --- supports

    @Test
    void supports_apiKeyAuthenticationClass_returnsTrue() {
        assertThat(provider.supports(ApiKeyAuthentication.class)).isTrue();
    }

    @Test
    void supports_otherClass_returnsFalse() {
        assertThat(provider.supports(Object.class)).isFalse();
    }
}
