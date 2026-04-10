package com.atyranski.trading.infrastructure.output.dynamodb.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;

@Data
@SuperBuilder
@DynamoDbBean
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEntity {

    @Getter(onMethod_ = {@DynamoDbPartitionKey})
    protected String PK;

    @Getter(onMethod_ = {@DynamoDbSortKey})
    protected String SK;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "EntityType")})
    protected String entityType;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "CreatedAt")})
    protected Instant createdAt;

    @Getter(onMethod_ = {@DynamoDbAttribute(value = "UpdatedAt")})
    protected Instant updatedAt;

}
