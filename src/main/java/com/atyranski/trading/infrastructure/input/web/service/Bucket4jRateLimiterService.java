package com.atyranski.trading.infrastructure.input.web.service;

import com.atyranski.trading.infrastructure.input.web.exception.ApiRateExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
public class Bucket4jRateLimiterService implements RateLimiterService {

    private static final Long NANOS = 1_000_000_000L;

    private static final Long CAPACITY = 1_000L;
    private static final Duration REFILL_INTERVAL = Duration.ofMinutes(1);

    private final Bucket bucket;

    public Bucket4jRateLimiterService() {
        bucket = initializeBucket(CAPACITY, REFILL_INTERVAL);
    }

    public Bucket4jRateLimiterService(long capacity, Duration refillInterval) {
        bucket = initializeBucket(capacity, refillInterval);
    }

    public void tryConsumeRateLimited() throws ApiRateExceededException {
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (!probe.isConsumed()) {
            final long waitSeconds = probe.getNanosToWaitForRefill() / NANOS;
            throw new ApiRateExceededException(
                    "API rate limit exceeded (too many calls). Please try again later",
                    waitSeconds
            );
        }
    }

    private Bucket initializeBucket(Long capacity, Duration refillInterval) {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(capacity)
                        .refillIntervally(capacity, refillInterval)
                        .build())
                .build();
    }

}
