package com.atyranski.trading.infrastructure.input.web.model.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ApiErrorDto<T>(
        Instant timestamp,
        int status,
        T content,
        String requestPath
) { }
