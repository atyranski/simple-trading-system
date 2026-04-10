package com.atyranski.trading.infrastructure.output.dynamodb.mapper;

import com.atyranski.trading.domain.model.order.Order;
import com.atyranski.trading.domain.model.order.OrderItem;
import com.atyranski.trading.domain.model.order.OrderStatus;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderEntityMapperTest {

    private final OrderEntityMapper mapper = new OrderEntityMapper();

    private Order buildOrder(OrderStatus status, List<OrderItem> items) {
        return Order.builder()
                .id(UUID.fromString("11111111-1111-1111-1111-111111111111"))
                .userId("user-42")
                .status(status)
                .items(items)
                .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
                .updatedAt(Instant.parse("2025-01-01T00:00:00Z"))
                .build();
    }

    // --- toEntity

    @Test
    void toEntity_order_setsCorrectPKAndSK() {
        var order = buildOrder(OrderStatus.ACCEPTED, List.of());

        var entity = mapper.toEntity(order);

        assertThat(entity.getPK()).isEqualTo("USER#user-42");
        assertThat(entity.getSK()).isEqualTo("ORDER#11111111-1111-1111-1111-111111111111");
    }

    @Test
    void toEntity_order_mapsAllFields() {
        var order = buildOrder(OrderStatus.COMPLETED, List.of());

        var entity = mapper.toEntity(order);

        assertThat(entity.getOrderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(entity.getUserId()).isEqualTo("user-42");
        assertThat(entity.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(entity.getEntityType()).isEqualTo("OrderEntity");
        assertThat(entity.getCreatedAt()).isEqualTo(Instant.parse("2025-01-01T00:00:00Z"));
        assertThat(entity.getUpdatedAt()).isEqualTo(Instant.parse("2025-01-01T00:00:00Z"));
    }

    // --- toEntity

    @Test
    void toEntity_orderItem_setsCorrectPKAndSK() {
        var item = OrderItem.builder().symbol("AAPL").quantity(5L).price(BigDecimal.valueOf(189.12)).build();
        var order = buildOrder(OrderStatus.ACCEPTED, List.of(item));

        var entity = mapper.toEntity(order, item);

        assertThat(entity.getPK()).isEqualTo("USER#user-42");
        assertThat(entity.getSK()).isEqualTo("ORDER_ITEM#11111111-1111-1111-1111-111111111111#AAPL");
    }

    @Test
    void toEntity_orderItem_setsCorrectGsiKeys() {
        var item = OrderItem.builder().symbol("AAPL").quantity(5L).price(BigDecimal.valueOf(100.00)).build();
        var order = buildOrder(OrderStatus.ACCEPTED, List.of(item));

        var entity = mapper.toEntity(order, item);

        assertThat(entity.getGsiPortfolioPK()).isEqualTo("USER#user-42");
        assertThat(entity.getGsiPortfolioSK()).isEqualTo("STATUS#ACCEPTED");
    }

    @Test
    void toEntity_orderItem_withCompletedStatus_setsCompletedGsiSK() {
        var item = OrderItem.builder().symbol("MSFT").quantity(2L).price(BigDecimal.valueOf(400.00)).build();
        var order = buildOrder(OrderStatus.COMPLETED, List.of(item));

        var entity = mapper.toEntity(order, item);

        assertThat(entity.getGsiPortfolioSK()).isEqualTo("STATUS#COMPLETED");
    }

    @Test
    void toEntity_orderItem_mapsAllPayloadFields() {
        var item = OrderItem.builder().symbol("TSLA").quantity(3L).price(BigDecimal.valueOf(215.40)).build();
        var order = buildOrder(OrderStatus.ACCEPTED, List.of(item));

        var entity = mapper.toEntity(order, item);

        assertThat(entity.getSymbol()).isEqualTo("TSLA");
        assertThat(entity.getQuantity()).isEqualTo(3L);
        assertThat(entity.getPriceAtPurchase()).isEqualByComparingTo(BigDecimal.valueOf(215.40));
        assertThat(entity.getOrderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(entity.getUserId()).isEqualTo("user-42");
        assertThat(entity.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(entity.getEntityType()).isEqualTo("OrderItemEntity");
    }

    // --- toEntities

    @Test
    void toEntities_twoItems_returnsTwoEntities() {
        var item1 = OrderItem.builder().symbol("AAPL").quantity(5L).price(BigDecimal.ONE).build();
        var item2 = OrderItem.builder().symbol("MSFT").quantity(2L).price(BigDecimal.TEN).build();
        var order = buildOrder(OrderStatus.ACCEPTED, List.of(item1, item2));

        var entities = mapper.toEntities(order, List.of(item1, item2));

        assertThat(entities).hasSize(2);
        assertThat(entities.get(0).getSymbol()).isEqualTo("AAPL");
        assertThat(entities.get(1).getSymbol()).isEqualTo("MSFT");
    }

    // --- toDomain

    @Test
    void toDomain_orderEntity_mapsAllFields() {
        var entity = new OrderEntity();
        entity.setOrderId("11111111-1111-1111-1111-111111111111");
        entity.setUserId("user-42");
        entity.setOrderStatus(OrderStatus.ACCEPTED);
        entity.setCreatedAt(Instant.parse("2025-01-01T00:00:00Z"));
        entity.setUpdatedAt(Instant.parse("2025-01-01T00:00:00Z"));

        var domain = mapper.toDomain(entity, List.of());

        assertThat(domain.getId()).isEqualTo(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        assertThat(domain.getUserId()).isEqualTo("user-42");
        assertThat(domain.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(domain.getItems()).isEmpty();
    }

    @Test
    void toDomain_orderItemEntity_mapsAllFields() {
        var entity = new OrderItemEntity();
        entity.setSymbol("AAPL");
        entity.setQuantity(5L);
        entity.setPriceAtPurchase(BigDecimal.valueOf(189.12));

        var domain = mapper.toDomain(entity);

        assertThat(domain.getSymbol()).isEqualTo("AAPL");
        assertThat(domain.getQuantity()).isEqualTo(5L);
        assertThat(domain.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
    }

    @Test
    void toDomain_orderWithItems_mapsItems() {
        var orderEntity = new OrderEntity();
        orderEntity.setOrderId("11111111-1111-1111-1111-111111111111");
        orderEntity.setUserId("user-42");
        orderEntity.setOrderStatus(OrderStatus.COMPLETED);
        orderEntity.setCreatedAt(Instant.now());
        orderEntity.setUpdatedAt(Instant.now());

        var itemEntity1 = new OrderItemEntity();
        itemEntity1.setSymbol("AAPL");
        itemEntity1.setQuantity(5L);
        itemEntity1.setPriceAtPurchase(BigDecimal.valueOf(189.12));

        var itemEntity2 = new OrderItemEntity();
        itemEntity2.setSymbol("MSFT");
        itemEntity2.setQuantity(2L);
        itemEntity2.setPriceAtPurchase(BigDecimal.valueOf(402.33));

        var domain = mapper.toDomain(orderEntity, List.of(itemEntity1, itemEntity2));

        assertThat(domain.getItems()).hasSize(2);
        assertThat(domain.getItems().get(0).getSymbol()).isEqualTo("AAPL");
        assertThat(domain.getItems().get(1).getSymbol()).isEqualTo("MSFT");
    }
}
