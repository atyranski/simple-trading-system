package com.atyranski.trading.application.port.input.response;

import com.atyranski.trading.domain.model.order.OrderStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OrderResult(
        String orderId,
        OrderStatus status,
        Integer itemsReceived,
        String errorMessage
) {}
