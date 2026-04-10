package com.atyranski.trading.application.service;

import com.atyranski.trading.application.port.input.OrderService;
import com.atyranski.trading.application.port.input.command.PlaceOrderCommand;
import com.atyranski.trading.application.port.input.command.UpdateOrderCommand;
import com.atyranski.trading.application.port.input.response.OrderResult;
import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.application.port.output.OrderPort;
import com.atyranski.trading.domain.exception.ResourceNotFoundException;
import com.atyranski.trading.domain.exception.ValidationException;
import com.atyranski.trading.domain.model.asset.Asset;
import com.atyranski.trading.domain.model.order.Order;
import com.atyranski.trading.domain.model.order.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.atyranski.trading.domain.model.order.OrderStatus.ACCEPTED;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderManagementService implements OrderService {

    private final AssetPort assetPort;
    private final OrderPort orderPort;

    @Override
    public OrderResult placeOrder(PlaceOrderCommand command) {
        final List<PlaceOrderCommand.OrderAssetRequest> assets = command.assets();
        final Instant timestamp = Instant.now();

        if (Objects.isNull(assets) || assets.isEmpty()) {
            throw new ValidationException("Order placement request must contain at least one asset.");
        }
        if (assets.size() > 300) {
            throw new ValidationException("Order placement can contain at most 300 assets.");
        }

        if (StringUtils.isBlank(command.userId())) {
            throw new ValidationException("Order placement request is missing user ID.");
        }

        final List<String> duplicatedSymbols = assets.stream()
                .collect(Collectors.groupingBy(PlaceOrderCommand.OrderAssetRequest::symbol, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .sorted().toList();
        if (!duplicatedSymbols.isEmpty()) {
            throw new ValidationException("Order placement contains duplicated symbols: {0}", duplicatedSymbols);
        }

        final List<String> nonPositiveQuantities = assets.stream()
                .filter(request -> request.quantity() <= 0)
                .map(PlaceOrderCommand.OrderAssetRequest::symbol)
                .toList();
        if (!nonPositiveQuantities.isEmpty()) {
            throw new ValidationException(
                    "Order placement contains invalid (non-positive) quantities for symbols: {0}",
                    nonPositiveQuantities
            );
        }

        final List<String> invalidAssets = new ArrayList<>();
        final List<OrderItem> orderItems = assets.stream()
                .map(request -> {
                    Optional<Asset> optional = assetPort.getAsset(request.symbol());
                    if (optional.isEmpty()) {
                        invalidAssets.add(request.symbol());
                        return null;
                    }
                    return optional
                            .map(asset -> OrderItem.builder()
                                    .symbol(asset.getSymbol())
                                    .price(asset.getPrice())
                                    .quantity(request.quantity())
                                    .build())
                            .orElse(null);
                })
                .filter(Objects::nonNull)
                .toList();
        if (!invalidAssets.isEmpty()) {
            throw new ValidationException("Order placement contains invalid symbols: {0}", invalidAssets);
        }

        final Order order = Order.builder()
                .id(UUID.randomUUID())
                .userId(command.userId())
                .status(ACCEPTED)
                .items(orderItems)
                .createdAt(timestamp)
                .updatedAt(timestamp)
                .build();

        orderPort.saveOrder(order);

        return OrderResult.builder()
                .orderId(order.getId().toString())
                .status(order.getStatus())
                .itemsReceived(orderItems.size())
                .build();
    }

    @Override
    public OrderResult updateOrder(UpdateOrderCommand command) {
        if (StringUtils.isBlank(command.orderId())) {
            throw new ValidationException("Order update is missing orderId.");
        }
        if (StringUtils.isBlank(command.userId())) {
            throw new ValidationException("Order update is missing userId.");
        }
        if (Objects.isNull(command.status())) {
            throw new ValidationException("Order update is missing status.");
        }

        if (ACCEPTED.equals(command.status())) {
            throw new ValidationException("Can't update order status to 'ACCEPTED'.");
        }

        Order order = orderPort.getOrder(command.userId(), command.orderId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageFormat.format(
                        "There is no such order with id ''{0}'' for user with id ''{1}''",
                        command.orderId(),
                        command.userId()
                )));

        order.setStatus(command.status());
        order.setUpdatedAt(Instant.now());
        orderPort.saveOrder(order);

        return OrderResult.builder()
                .orderId(order.getId().toString())
                .status(order.getStatus())
                .build();
    }
}
