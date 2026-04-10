package com.atyranski.trading.application.port.input.command;

import java.util.List;

public record PlaceOrderCommand(
        String userId,
        List<OrderAssetRequest> assets
) {
    public record OrderAssetRequest(
            String symbol,
            Long quantity
    ) {}
}
