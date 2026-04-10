package com.atyranski.trading.infrastructure.output.dynamodb.entity;

import com.atyranski.trading.infrastructure.output.dynamodb.annotation.DynamoDbTableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.math.BigDecimal;

@Data
@SuperBuilder
@DynamoDbBean
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDbTableName(name = "TradingTable")
public class AssetEntity extends BaseEntity {

    public static final String PK_VALUE = "ASSET";
    public static final String SK_FORMAT = "SYMBOL#{symbol}";

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Symbol")})
    private String symbol;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Name")})
    private String name;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "Price")})
    private BigDecimal price;

}
