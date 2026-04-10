package com.atyranski.trading.application.port.input;

import com.atyranski.trading.application.port.input.command.PlaceOrderCommand;
import com.atyranski.trading.application.port.input.command.UpdateOrderCommand;
import com.atyranski.trading.application.port.input.response.OrderResult;

public interface OrderService {

    OrderResult placeOrder(PlaceOrderCommand command);

    OrderResult updateOrder(UpdateOrderCommand command);

}
