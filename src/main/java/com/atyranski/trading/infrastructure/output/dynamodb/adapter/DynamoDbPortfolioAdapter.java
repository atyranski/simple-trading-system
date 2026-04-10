package com.atyranski.trading.infrastructure.output.dynamodb.adapter;

import com.atyranski.trading.application.port.output.PortfolioPort;
import com.atyranski.trading.domain.model.portfolio.Portfolio;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import static com.atyranski.trading.domain.model.order.OrderStatus.COMPLETED;
import static com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity.GSI_PORTFOLIO_PK_FORMAT;
import static com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity.GSI_PORTFOLIO_SK_FORMAT;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamoDbPortfolioAdapter implements PortfolioPort {

    private final DynamoDbTemplate dynamoDbTemplate;

    @Override
    public List<Portfolio> getUserPortfolio(
            @NotBlank(message = "The 'userId' parameter is required for getting portfolio.") String userId
    ) {
        final String gsiPartitionKey = GSI_PORTFOLIO_PK_FORMAT.replace("{userId}", userId);
        final String gsiSortKey = GSI_PORTFOLIO_SK_FORMAT.replace("{status}", COMPLETED.name());

        final QueryEnhancedRequest request = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.sortBeginsWith(
                        Key.builder()
                                .partitionValue(gsiPartitionKey)
                                .sortValue(gsiSortKey)
                                .build()))
                .build();
        final PageIterable<OrderItemEntity> itemEntities = dynamoDbTemplate.query(
                request,
                OrderItemEntity.class,
                OrderItemEntity.PORTFOLIO_INDEX_NAME
        );

        return itemEntities.items().stream()
                .collect(Collectors.groupingBy(OrderItemEntity::getSymbol))
                .entrySet().stream()
                .map(entry -> {
                    final String symbol = entry.getKey();
                    final List<OrderItemEntity> orderItems = entry.getValue();
                    // Total quantity == sum of weights for weighted average
                    final long totalQuantity = orderItems.stream()
                            .mapToLong(OrderItemEntity::getQuantity)
                            .sum();
                    final BigDecimal averagePrice = orderItems.stream()
                            .map(item -> item.getPriceAtPurchase()
                                    .multiply(BigDecimal.valueOf(item.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(totalQuantity), RoundingMode.HALF_EVEN)
                            .setScale(2, RoundingMode.HALF_EVEN);
                    return Portfolio.builder()
                            .symbol(symbol)
                            .totalQuantity(totalQuantity)
                            .averagePrice(averagePrice)
                            .build();
                })
                .toList();
    }
}
