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
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;

import java.math.BigDecimal;

@Data
@SuperBuilder
@DynamoDbBean
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDbTableName(name = "TradingTable")
public class OrderItemEntity extends BaseEntity {

    public static final String PK_FORMAT = "USER#{userId}";
    public static final String SK_FORMAT = "ORDER_ITEM#{orderId}#{symbol}";

    public static final String GSI_PORTFOLIO_PK_FORMAT = "USER#{userId}";
    public static final String GSI_PORTFOLIO_SK_FORMAT = "STATUS#{status}";

    public static final String PORTFOLIO_INDEX_NAME = "PortfolioIndex";

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "OrderId")})
    private String orderId;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "UserId")})
    private String userId;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Symbol")})
    private String symbol;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Quantity")})
    private Long quantity;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "PriceAtPurchase")})
    private BigDecimal priceAtPurchase;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Status")})
    private OrderStatus status;

    @Getter(onMethod_ = {
            @DynamoDbAttribute(value = "GSI_PortfolioPK"),
            @DynamoDbSecondaryPartitionKey(indexNames = {PORTFOLIO_INDEX_NAME})
    })
    private String gsiPortfolioPK;

    @Getter(onMethod_ = {
            @DynamoDbAttribute(value = "GSI_PortfolioSK"),
            @DynamoDbSecondarySortKey(indexNames = {PORTFOLIO_INDEX_NAME}),
    })
    private String gsiPortfolioSK;

}
