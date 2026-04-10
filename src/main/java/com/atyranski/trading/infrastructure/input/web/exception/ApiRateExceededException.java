package com.atyranski.trading.infrastructure.input.web.exception;

import lombok.Getter;

@Getter
public class ApiRateExceededException extends RuntimeException {

    private final long waitSeconds;

    public ApiRateExceededException(String message, long waitSeconds) {
        super(message);
        this.waitSeconds = waitSeconds;
    }

}
