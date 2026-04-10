package com.atyranski.trading.infrastructure.output.dynamodb.adapter;

import com.atyranski.trading.domain.model.order.Order;
import com.atyranski.trading.domain.model.order.OrderItem;
import com.atyranski.trading.domain.model.order.OrderStatus;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.mapper.OrderEntityMapper;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamoDbOrderAdapterTest {


    @Mock
    private DynamoDbTemplate dynamoDbTemplate;

    @Mock
    private OrderEntityMapper orderEntityMapper;

    @InjectMocks
    private DynamoDbOrderAdapter adapter;

    // --- helpers

    @Test
    void getOrder_orderNotFound_returnsEmptyList() {
        when(dynamoDbTemplate.load(any(Key.class), eq(OrderEntity.class))).thenReturn(null);

        var result = adapter.getOrder("user-1", "order-1");

        assertThat(result).isEmpty();
        verify(dynamoDbTemplate, never()).query(any(QueryEnhancedRequest.class), eq(OrderItemEntity.class));
    }

    @Test
    void getOrder_orderFound_queriesItemsAndReturnsMappedDomain() {
        var orderEntity = OrderEntity.builder()
                .orderId("order-1")
                .userId("user-1")
                .orderStatus(OrderStatus.ACCEPTED)
                .build();

        var itemEntity = OrderItemEntity.builder()
                .orderId("order-1")
                .userId("user-1")
                .symbol("AAPL")
                .quantity(10L)
                .priceAtPurchase(BigDecimal.valueOf(189.12))
                .build();

        var expectedOrder = buildOrder(List.of(
                OrderItem.builder().symbol("AAPL").quantity(10L).price(BigDecimal.valueOf(189.12)).build()
        ));

        mockQuery(List.of(itemEntity));
        when(dynamoDbTemplate.load(any(Key.class), eq(OrderEntity.class))).thenReturn(orderEntity);
        when(orderEntityMapper.toDomain(orderEntity, List.of(itemEntity))).thenReturn(expectedOrder);

        var result = adapter.getOrder("user-1", "order-1");

        assertThat(result).isPresent();
        assertThat(result.get().getUserId()).isEqualTo("user-1");
        assertThat(result.get().getItems()).hasSize(1);
        assertThat(result.get().getItems().getFirst().getSymbol()).isEqualTo("AAPL");
        verify(orderEntityMapper).toDomain(orderEntity, List.of(itemEntity));
    }

    @Test
    void getOrder_orderFoundWithNoItems_returnsDomainWithEmptyItemList() {
        var orderEntity = new OrderEntity();
        orderEntity.setOrderId("order-1");
        orderEntity.setUserId("user-1");
        orderEntity.setOrderStatus(OrderStatus.ACCEPTED);

        var expectedOrder = buildOrder(List.of());

        mockQuery(List.of());
        when(dynamoDbTemplate.load(any(Key.class), eq(OrderEntity.class))).thenReturn(orderEntity);
        when(orderEntityMapper.toDomain(orderEntity, List.of())).thenReturn(expectedOrder);

        var result = adapter.getOrder("user-1", "order-1");

        assertThat(result).isPresent();
        assertThat(result.get().getItems()).isEmpty();
    }

    // --- helpers

    @Test
    void saveOrder_savesOrderEntityThenAllItemEntities() {
        var item1 = OrderItem.builder().symbol("AAPL").quantity(5L).price(BigDecimal.valueOf(189.12)).build();
        var item2 = OrderItem.builder().symbol("TSLA").quantity(3L).price(BigDecimal.valueOf(215.40)).build();
        var order = buildOrder(List.of(item1, item2));

        var orderEntity = new OrderEntity();
        var itemEntity1 = new OrderItemEntity();
        var itemEntity2 = new OrderItemEntity();

        when(orderEntityMapper.toEntity(order)).thenReturn(orderEntity);
        when(orderEntityMapper.toEntities(order, List.of(item1, item2)))
                .thenReturn(List.of(itemEntity1, itemEntity2));

        adapter.saveOrder(order);

        verify(dynamoDbTemplate).save(orderEntity);
        verify(dynamoDbTemplate, times(2)).save(any(OrderItemEntity.class));
    }

    @Test
    void saveOrder_orderWithNoItems_savesOnlyOrderEntity() {
        var order = buildOrder(List.of());
        var orderEntity = new OrderEntity();

        when(orderEntityMapper.toEntity(order)).thenReturn(orderEntity);
        when(orderEntityMapper.toEntities(order, List.of())).thenReturn(List.of());

        adapter.saveOrder(order);

        verify(dynamoDbTemplate).save(orderEntity);
        // no item saves
        verify(orderEntityMapper).toEntities(order, List.of());
    }

    // --- helpers

    @SuppressWarnings("unchecked")
    private void mockQuery(List<OrderItemEntity> entities) {
        PageIterable<OrderItemEntity> pageIterable = mock(PageIterable.class);
        when(pageIterable.items()).thenReturn(entities::iterator);
        when(dynamoDbTemplate.query(
                any(QueryEnhancedRequest.class),
                eq(OrderItemEntity.class)
        )).thenReturn(pageIterable);
    }


    private Order buildOrder(List<OrderItem> items) {
        return Order.builder()
                .id(UUID.randomUUID())
                .userId("user-1")
                .status(OrderStatus.ACCEPTED)
                .items(items)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

}
