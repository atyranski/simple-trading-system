package com.atyranski.trading.infrastructure.output.dynamodb.config;

import com.atyranski.trading.infrastructure.output.dynamodb.annotation.DynamoDbTableName;
import io.awspring.cloud.dynamodb.DynamoDbTableNameResolver;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
public class DynamoDbCustomNameResolver implements DynamoDbTableNameResolver {

    @NotNull
    @Override
    public <T> String resolve(@NonNull Class<T> clazz) {
        return clazz.getAnnotation(DynamoDbTableName.class).name();
    }
}
