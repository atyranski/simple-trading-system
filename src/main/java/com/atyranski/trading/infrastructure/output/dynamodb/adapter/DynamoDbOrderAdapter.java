package com.atyranski.trading.infrastructure.output.dynamodb.adapter;

import com.atyranski.trading.application.port.output.OrderPort;
import com.atyranski.trading.domain.model.order.Order;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.mapper.OrderEntityMapper;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamoDbOrderAdapter implements OrderPort {

    private final DynamoDbTemplate dynamoDbTemplate;
    private final OrderEntityMapper orderEntityMapper;

    @Override
    public Optional<Order> getOrder(String userId, String orderId) {
        final Key orderKey = Key.builder()
                .partitionValue(OrderEntity.PK_FORMAT.replace("{userId}", userId))
                .sortValue(OrderEntity.SK_FORMAT.replace("{orderId}", orderId))
                .build();
        return Optional
                .ofNullable(dynamoDbTemplate.load(orderKey, OrderEntity.class))
                .map(entity -> {
                    final String itemPk = OrderItemEntity.PK_FORMAT.replace("{userId}", userId);
                    final String itemSk = OrderItemEntity.SK_FORMAT
                            .replace("{orderId}", orderId)
                            .replace("#{symbol}", StringUtils.EMPTY);
                    final QueryEnhancedRequest request = QueryEnhancedRequest.builder()
                            .queryConditional(QueryConditional.sortBeginsWith(Key.builder()
                                            .partitionValue(itemPk)
                                            .sortValue(itemSk)
                                    .build()))
                            .build();
                    final List<OrderItemEntity> orderItems = dynamoDbTemplate.query(request, OrderItemEntity.class)
                            .items().stream().toList();
                    return orderEntityMapper.toDomain(entity, orderItems);
                });
    }

    @Override
    public void saveOrder(Order order) {
        final OrderEntity orderEntity = orderEntityMapper.toEntity(order);
        dynamoDbTemplate.save(orderEntity);

        orderEntityMapper.toEntities(order, order.getItems())
                .forEach(dynamoDbTemplate::save);
    }

}
