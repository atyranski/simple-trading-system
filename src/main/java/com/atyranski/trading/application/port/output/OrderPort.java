package com.atyranski.trading.application.port.output;

import com.atyranski.trading.domain.model.order.Order;

import java.util.Optional;

public interface OrderPort {

    Optional<Order> getOrder(String userId, String orderId);

    void saveOrder(Order order);

}
