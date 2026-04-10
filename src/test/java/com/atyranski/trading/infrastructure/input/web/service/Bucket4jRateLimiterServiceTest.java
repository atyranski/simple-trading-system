package com.atyranski.trading.infrastructure.input.web.service;

import com.atyranski.trading.infrastructure.input.web.exception.ApiRateExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.*;

class Bucket4jRateLimiterServiceTest {

    private Bucket4jRateLimiterService service;

    @BeforeEach
    void setup() {
        service = new Bucket4jRateLimiterService(10, Duration.ofSeconds(10));
    }

    // --- tryConsumeRateLimited

    @Test
    void tryConsumeRateLimited_freshBucket_doesNotThrow() {
        assertThatCode(service::tryConsumeRateLimited)
                .doesNotThrowAnyException();
    }

    @Test
    void tryConsumeRateLimited_multipleCallsUnderCapacity_allSucceed() {
        assertThatCode(() -> {
            for (int i = 0; i < 10; i++) {
                service.tryConsumeRateLimited();
            }
        }).doesNotThrowAnyException();
    }

    @Test
    void tryConsumeRateLimited_multipleCallsExceedCapacity_lastFails() {
        assertThatCode(() -> {
            for (int i = 0; i < 10; i++) {
                service.tryConsumeRateLimited();
            }
        }).doesNotThrowAnyException();
        assertThatThrownBy(() -> service.tryConsumeRateLimited())
                .isInstanceOf(ApiRateExceededException.class)
                .hasMessageContaining("too many calls");
    }

    @Test
    void apiRateExceededException_storesWaitSeconds() {
        var exception = new ApiRateExceededException("Too many requests.", 30L);

        assertThat(exception.getWaitSeconds()).isEqualTo(30L);
        assertThat(exception.getMessage()).contains("Too many requests");
    }
}
