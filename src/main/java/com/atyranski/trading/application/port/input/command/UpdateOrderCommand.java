package com.atyranski.trading.application.port.input.command;

import com.atyranski.trading.domain.model.order.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderCommand(
        @NotBlank(message = "The 'orderId' parameter is required for updating order.") 
        String orderId,

        @NotBlank(message = "The 'userId' parameter is required for updating order.") 
        String userId,

        @NotNull(message = "The 'status' parameter is required for updating order.") 
        OrderStatus status
) {}
