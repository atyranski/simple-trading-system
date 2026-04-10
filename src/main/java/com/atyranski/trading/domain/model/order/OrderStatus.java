package com.atyranski.trading.domain.model.order;

import java.text.MessageFormat;

public enum OrderStatus {

    ACCEPTED,

    COMPLETED,

    REJECTED;

    public static OrderStatus fromValue(String name) {
        for (OrderStatus orderStatus : OrderStatus.values()) {
            if (orderStatus.name().equalsIgnoreCase(name)) {
                return orderStatus;
            }
        }

        throw new IllegalArgumentException(
                MessageFormat.format("There is no OrderStatus of name ''{0}''", name)
        );
    }

}
