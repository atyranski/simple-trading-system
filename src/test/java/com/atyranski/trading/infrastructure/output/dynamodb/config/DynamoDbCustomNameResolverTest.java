package com.atyranski.trading.infrastructure.output.dynamodb.config;

import com.atyranski.trading.infrastructure.output.dynamodb.entity.AssetEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DynamoDbCustomNameResolverTest {

    private final DynamoDbCustomNameResolver resolver = new DynamoDbCustomNameResolver();

    @Test
    void resolve_assetEntity_returnsTradingTable() {
        assertThat(resolver.resolve(AssetEntity.class)).isEqualTo("TradingTable");
    }

    @Test
    void resolve_orderEntity_returnsTradingTable() {
        assertThat(resolver.resolve(OrderEntity.class)).isEqualTo("TradingTable");
    }

    @Test
    void resolve_orderItemEntity_returnsTradingTable() {
        assertThat(resolver.resolve(OrderItemEntity.class)).isEqualTo("TradingTable");
    }
}
