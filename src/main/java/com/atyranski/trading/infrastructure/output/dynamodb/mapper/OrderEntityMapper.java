package com.atyranski.trading.infrastructure.output.dynamodb.mapper;

import com.atyranski.trading.domain.model.order.Order;
import com.atyranski.trading.domain.model.order.OrderItem;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEntityMapper {

    public OrderEntity toEntity(Order order) {
        final OrderEntity entity = new OrderEntity();
        entity.setPK(OrderEntity.PK_FORMAT.replace("{userId}", order.getUserId()));
        entity.setSK(OrderEntity.SK_FORMAT.replace("{orderId}", order.getId().toString()));
        entity.setEntityType(OrderEntity.class.getSimpleName());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        entity.setOrderId(order.getId().toString());
        entity.setUserId(order.getUserId());
        entity.setOrderStatus(order.getStatus());

        return entity;
    }

    public List<OrderItemEntity> toEntities(Order order, List<OrderItem> orderItems) {
        return orderItems.stream().map(item -> toEntity(order, item)).toList();
    }

    public OrderItemEntity toEntity(Order order, OrderItem orderItem) {
        final OrderItemEntity entity = new OrderItemEntity();
        entity.setPK(OrderItemEntity.PK_FORMAT.replace("{userId}", order.getUserId()));
        entity.setSK(OrderItemEntity.SK_FORMAT
                .replace("{orderId}", order.getId().toString())
                .replace("{symbol}", orderItem.getSymbol()));
        entity.setGsiPortfolioPK(OrderItemEntity.GSI_PORTFOLIO_PK_FORMAT
                .replace("{userId}", order.getUserId()));
        entity.setGsiPortfolioSK(OrderItemEntity.GSI_PORTFOLIO_SK_FORMAT
                .replace("{status}", order.getStatus().name()));
        entity.setEntityType(OrderItemEntity.class.getSimpleName());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        entity.setOrderId(order.getId().toString());
        entity.setUserId(order.getUserId());
        entity.setSymbol(orderItem.getSymbol());
        entity.setQuantity(orderItem.getQuantity());
        entity.setPriceAtPurchase(orderItem.getPrice());
        entity.setStatus(order.getStatus());

        return entity;
    }

    public Order toDomain(OrderEntity entity, List<OrderItemEntity> itemEntities) {
        final Order domain = new Order();
        domain.setId(UUID.fromString(entity.getOrderId()));
        domain.setUserId(entity.getUserId());
        domain.setStatus(entity.getOrderStatus());
        domain.setItems(toDomain(itemEntities));
        domain.setCreatedAt(entity.getCreatedAt());
        domain.setUpdatedAt(entity.getUpdatedAt());
        return domain;
    }

    public List<OrderItem> toDomain(List<OrderItemEntity> entities) {
        return entities.stream().map(this::toDomain).toList();
    }

    public OrderItem toDomain(OrderItemEntity entity) {
        final OrderItem domain = new OrderItem();
        domain.setSymbol(entity.getSymbol());
        domain.setQuantity(entity.getQuantity());
        domain.setPrice(entity.getPriceAtPurchase());
        return domain;
    }

}
