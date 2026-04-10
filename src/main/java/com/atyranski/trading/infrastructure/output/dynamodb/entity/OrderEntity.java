package com.atyranski.trading.infrastructure.output.dynamodb.entity;

import com.atyranski.trading.domain.model.order.OrderStatus;
import com.atyranski.trading.infrastructure.output.dynamodb.annotation.DynamoDbTableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Data
@SuperBuilder
@DynamoDbBean
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDbTableName(name = "TradingTable")
public class OrderEntity extends BaseEntity {

    public static final String PK_FORMAT = "USER#{userId}";
    public static final String SK_FORMAT = "ORDER#{orderId}";

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "OrderId")})
    private String orderId;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "UserId")})
    private String userId;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Status")})
    private OrderStatus orderStatus;

}
