package com.atyranski.trading.infrastructure.input.web.model.constant;

import lombok.Getter;

@Getter
public enum CustomHttpHeader {

    X_REQUEST_ID("X-Request-Id"),
    X_FORWARDED_FOR("X-Forwarded-For"),
    X_API_KEY("X-Api-Key"),
    X_RATE_LIMIT_RETRY_AFTER_SECONDS("X-Rate-Limit-Retry-After-Seconds");

    private final String value;

    CustomHttpHeader(String value) {
        this.value = value;
    }
}
