package com.atyranski.trading.infrastructure.input.web.model.constant;

import lombok.Getter;

@Getter
public enum ContextParam {

    REQUEST_ID("requestId"),
    START_TIME("startTime");

    private final String value;

    ContextParam(String value) {
        this.value = value;
    }
}
