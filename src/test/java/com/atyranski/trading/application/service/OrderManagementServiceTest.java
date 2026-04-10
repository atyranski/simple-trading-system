package com.atyranski.trading.application.service;

import com.atyranski.trading.application.port.input.command.PlaceOrderCommand;
import com.atyranski.trading.application.port.input.command.PlaceOrderCommand.OrderAssetRequest;
import com.atyranski.trading.application.port.input.command.UpdateOrderCommand;
import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.application.port.output.OrderPort;
import com.atyranski.trading.domain.exception.ResourceNotFoundException;
import com.atyranski.trading.domain.exception.ValidationException;
import com.atyranski.trading.domain.model.asset.Asset;
import com.atyranski.trading.domain.model.order.Order;
import com.atyranski.trading.domain.model.order.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderManagementServiceTest {

    @Mock
    private AssetPort assetPort;

    @Mock
    private OrderPort orderPort;

    @InjectMocks
    private OrderManagementService service;

    // --- placeOrder

    @Test
    void placeOrder_nullAssets_throwsValidationException() {
        var command = new PlaceOrderCommand("user-1", null);

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("at least one asset");

        verify(orderPort, never()).saveOrder(any());
    }

    @Test
    void placeOrder_emptyAssets_throwsValidationException() {
        var command = new PlaceOrderCommand("user-1", List.of());

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("at least one asset");
    }

    @Test
    void placeOrder_moreThan300Assets_throwsValidationException() {
        var assets = IntStream.rangeClosed(1, 301)
                .mapToObj(i -> new OrderAssetRequest("SYM" + i, 1L))
                .toList();
        var command = new PlaceOrderCommand("user-1", assets);

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("at most 300 assets");
    }

    @Test
    void placeOrder_blankUserId_throwsValidationException() {
        var assets = List.of(new OrderAssetRequest("AAPL", 1L));
        var command = new PlaceOrderCommand("", assets);

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("missing user ID");
    }

    @Test
    void placeOrder_duplicateSymbols_throwsValidationException() {
        var assets = List.of(
                new OrderAssetRequest("AAPL", 1L),
                new OrderAssetRequest("AAPL", 2L)
        );
        var command = new PlaceOrderCommand("user-1", assets);

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("duplicated symbols");
    }

    @Test
    void placeOrder_zeroQuantity_throwsValidationException() {
        var assets = List.of(new OrderAssetRequest("AAPL", 0L));
        var command = new PlaceOrderCommand("user-1", assets);

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("non-positive");
    }

    @Test
    void placeOrder_negativeQuantity_throwsValidationException() {
        var assets = List.of(new OrderAssetRequest("AAPL", -5L));
        var command = new PlaceOrderCommand("user-1", assets);

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("non-positive");
    }

    @Test
    void placeOrder_unknownSymbol_throwsValidationException() {
        var assets = List.of(new OrderAssetRequest("UNKNOWN", 5L));
        var command = new PlaceOrderCommand("user-1", assets);
        when(assetPort.getAsset("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("invalid symbols");

        verify(orderPort, never()).saveOrder(any());
    }

    @Test
    void placeOrder_validSingleAsset_savesOrderWithAcceptedStatusAndReturnsResult() {
        var asset = Asset.builder()
                .symbol("AAPL")
                .name("Apple Inc.")
                .price(BigDecimal.valueOf(189.12))
                .build();
        var assets = List.of(new OrderAssetRequest("AAPL", 5L));
        var command = new PlaceOrderCommand("user-1", assets);
        when(assetPort.getAsset("AAPL")).thenReturn(Optional.of(asset));

        var result = service.placeOrder(command);

        assertThat(result.status()).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(result.itemsReceived()).isEqualTo(1);
        assertThat(result.orderId()).isNotNull();

        var captor = ArgumentCaptor.forClass(Order.class);
        verify(orderPort).saveOrder(captor.capture());
        var savedOrder = captor.getValue();
        assertThat(savedOrder.getUserId()).isEqualTo("user-1");
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(savedOrder.getItems()).hasSize(1);
        assertThat(savedOrder.getItems().getFirst().getSymbol()).isEqualTo("AAPL");
        assertThat(savedOrder.getItems().getFirst().getPrice()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
        assertThat(savedOrder.getItems().getFirst().getQuantity()).isEqualTo(5L);
    }

    // --- updateOrder

    @Test
    void updateOrder_blankOrderId_throwsValidationException() {
        var command = new UpdateOrderCommand("", "user-1", OrderStatus.COMPLETED);

        assertThatThrownBy(() -> service.updateOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("missing orderId");
    }

    @Test
    void updateOrder_blankUserId_throwsValidationException() {
        var command = new UpdateOrderCommand("order-1", "   ", OrderStatus.COMPLETED);

        assertThatThrownBy(() -> service.updateOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("missing userId");
    }

    @Test
    void updateOrder_nullStatus_throwsValidationException() {
        var command = new UpdateOrderCommand("order-1", "user-1", null);

        assertThatThrownBy(() -> service.updateOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("status");
    }

    @Test
    void updateOrder_statusAccepted_throwsValidationException() {
        var command = new UpdateOrderCommand("order-1", "user-1", OrderStatus.ACCEPTED);

        assertThatThrownBy(() -> service.updateOrder(command))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("'ACCEPTED'");
    }

    @Test
    void updateOrder_orderNotFound_throwsResourceNotFoundException() {
        var command = new UpdateOrderCommand("order-1", "user-1", OrderStatus.COMPLETED);
        when(orderPort.getOrder("user-1", "order-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateOrder(command))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateOrder_validCommand_updatesStatusAndReturnsResult() {
        var orderId = UUID.randomUUID();
        var existingOrder = Order.builder()
                .id(orderId)
                .userId("user-1")
                .status(OrderStatus.ACCEPTED)
                .items(List.of())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        var command = new UpdateOrderCommand(orderId.toString(), "user-1", OrderStatus.COMPLETED);
        when(orderPort.getOrder("user-1", orderId.toString())).thenReturn(Optional.of(existingOrder));

        var result = service.updateOrder(command);

        assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(result.orderId()).isEqualTo(orderId.toString());

        var captor = ArgumentCaptor.forClass(Order.class);
        verify(orderPort).saveOrder(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void updateOrder_validCommand_rejectsOrder() {
        var orderId = UUID.randomUUID();
        var existingOrder = Order.builder()
                .id(orderId)
                .userId("user-1")
                .status(OrderStatus.ACCEPTED)
                .items(List.of())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        var command = new UpdateOrderCommand(orderId.toString(), "user-1", OrderStatus.REJECTED);
        when(orderPort.getOrder("user-1", orderId.toString())).thenReturn(Optional.of(existingOrder));

        var result = service.updateOrder(command);

        assertThat(result.status()).isEqualTo(OrderStatus.REJECTED);
    }
}
