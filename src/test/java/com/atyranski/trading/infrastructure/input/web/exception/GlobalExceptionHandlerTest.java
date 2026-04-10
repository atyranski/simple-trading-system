package com.atyranski.trading.infrastructure.input.web.exception;

import com.atyranski.trading.domain.exception.ResourceNotFoundException;
import com.atyranski.trading.domain.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleValidationException_returns400WithMessage() {
        var exception = new ValidationException("Order placement request must contain at least one asset.");
        var request = httpServletRequest("/trading/api/v1/orders");
        var response = handler.handleValidationException(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getHeaders().containsHeader("Content-Type"));
        assertThat(response.getBody().content())
                .isEqualTo("Order placement request must contain at least one asset.");
    }

    @Test
    void handleNotFound_returns404WithMessage() {
        var exception = new ResourceNotFoundException("There is no Asset of symbol ''{0}''", "UNKNOWN");
        var request = httpServletRequest("/trading/api/v1/assets");

        var response = handler.handleNotFound(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getHeaders().containsHeader("Content-Type"));
        assertThat(response.getBody().content())
                .isEqualTo("There is no Asset of symbol 'UNKNOWN'");
    }

    @Test
    void handleTooManyRequests_returns429WithRetryAfterHeader() {
        var exception = new ApiRateExceededException("API rate limit exceeded (too many calls).", 30L);
        var request = httpServletRequest("/trading/api/v1/assets");
        var response = handler.handleTooManyRequests(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(429);
        assertThat(response.getHeaders().containsHeader("Content-Type"));
        assertThat(response.getHeaders().containsHeader("X-Rate-Limit-Retry-After-Seconds"));
        assertThat(response.getBody().content())
                .isEqualTo("API rate limit exceeded (too many calls).");
    }

    @Test
    void handleInternalServerError_returns500() {
        var exception = new RuntimeException("Unexpected error.");
        var request = httpServletRequest("/trading/api/v1/assets");
        var response = handler.handleInternalServerError(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
        assertThat(response.getHeaders().containsHeader("Content-Type"));
        assertThat(response.getBody().content())
                .isEqualTo("Unexpected error.");
    }

    private HttpServletRequest httpServletRequest(String contextPath) {
        var req = new MockHttpServletRequest();
        req.setContextPath(contextPath);
        return req;
    }
}
