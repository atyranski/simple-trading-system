package com.atyranski.trading.infrastructure.output.dynamodb.adapter;

import com.atyranski.trading.domain.model.order.OrderStatus;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.OrderItemEntity;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamoDbPortfolioAdapterTest {

    @Mock
    private DynamoDbTemplate dynamoDbTemplate;

    @InjectMocks
    private DynamoDbPortfolioAdapter adapter;

    // --- getUserPortfolio

    @Test
    void getUserPortfolio_noItems_returnsEmptyList() {
        mockQuery(List.of());

        var result = adapter.getUserPortfolio("user-1");

        assertThat(result).isEmpty();
        verify(dynamoDbTemplate, times(1))
                .query(
                        any(QueryEnhancedRequest.class),
                        eq(OrderItemEntity.class),
                        eq(OrderItemEntity.PORTFOLIO_INDEX_NAME)
                );
    }

    @Test
    void getUserPortfolio_singleItemSingleSymbol_returnsPortfolioWithExactPrice() {
        mockQuery(List.of(itemEntity("AAPL", 5L, new BigDecimal("100.00"))));

        var result = adapter.getUserPortfolio("user-1");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getSymbol()).isEqualTo("AAPL");
        assertThat(result.getFirst().getTotalQuantity()).isEqualTo(5L);
        assertThat(result.getFirst().getAveragePrice()).isEqualByComparingTo(new BigDecimal("100.00"));
        verify(dynamoDbTemplate, times(1))
                .query(
                        any(QueryEnhancedRequest.class),
                        eq(OrderItemEntity.class),
                        eq(OrderItemEntity.PORTFOLIO_INDEX_NAME)
                );
    }

    @Test
    void getUserPortfolio_twoItemsSameSymbol_returnsWeightedAverage() {
        // 5 shares @ 100 + 3 shares @ 120 → average = (500 + 360) / 8 = 107.50
        mockQuery(List.of(
                itemEntity("AAPL", 5L, new BigDecimal("100.00")),
                itemEntity("AAPL", 3L, new BigDecimal("120.00"))
        ));

        var result = adapter.getUserPortfolio("user-1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTotalQuantity()).isEqualTo(8L);
        assertThat(result.get(0).getAveragePrice()).isEqualByComparingTo(new BigDecimal("107.50"));
        verify(dynamoDbTemplate, times(1))
                .query(
                        any(QueryEnhancedRequest.class),
                        eq(OrderItemEntity.class),
                        eq(OrderItemEntity.PORTFOLIO_INDEX_NAME)
                );
    }

    @Test
    void getUserPortfolio_multipleSymbols_returnsGroupedPortfolio() {
        mockQuery(List.of(
                itemEntity("AAPL", 10L, new BigDecimal("200.00")),
                itemEntity("MSFT", 5L, new BigDecimal("400.00"))
        ));

        var result = adapter.getUserPortfolio("user-1");

        assertThat(result).hasSize(2);
        var bySymbol = result.stream()
                .collect(java.util.stream.Collectors.toMap(
                        com.atyranski.trading.domain.model.portfolio.Portfolio::getSymbol,
                        p -> p
                ));
        assertThat(bySymbol.get("AAPL").getTotalQuantity()).isEqualTo(10L);
        assertThat(bySymbol.get("AAPL").getAveragePrice()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(bySymbol.get("MSFT").getTotalQuantity()).isEqualTo(5L);
        assertThat(bySymbol.get("MSFT").getAveragePrice()).isEqualByComparingTo(new BigDecimal("400.00"));
        verify(dynamoDbTemplate, times(1))
                .query(
                        any(QueryEnhancedRequest.class),
                        eq(OrderItemEntity.class),
                        eq(OrderItemEntity.PORTFOLIO_INDEX_NAME)
                );
    }

    @Test
    void getUserPortfolio_averagePriceScaledToTwoDecimalPlaces() {
        // 1 share @ 100 + 2 shares @ 100 → average = 100.00 exactly
        mockQuery(List.of(
                itemEntity("AAPL", 1L, new BigDecimal("100.00")),
                itemEntity("AAPL", 2L, new BigDecimal("100.00"))
        ));

        var result = adapter.getUserPortfolio("user-1");

        assertThat(result.getFirst().getAveragePrice().scale()).isEqualTo(2);
        verify(dynamoDbTemplate, times(1))
                .query(
                        any(QueryEnhancedRequest.class),
                        eq(OrderItemEntity.class),
                        eq(OrderItemEntity.PORTFOLIO_INDEX_NAME)
                );
    }

    @SuppressWarnings("unchecked")
    private void mockQuery(List<OrderItemEntity> entities) {
        PageIterable<OrderItemEntity> pageIterable = mock(PageIterable.class);
        when(pageIterable.items()).thenReturn(entities::iterator);
        when(dynamoDbTemplate.query(
                any(QueryEnhancedRequest.class),
                eq(OrderItemEntity.class),
                eq(OrderItemEntity.PORTFOLIO_INDEX_NAME)
        )).thenReturn(pageIterable);
    }

    private OrderItemEntity itemEntity(String symbol, long quantity, BigDecimal price) {
        var entity = new OrderItemEntity();
        entity.setSymbol(symbol);
        entity.setQuantity(quantity);
        entity.setPriceAtPurchase(price);
        entity.setStatus(OrderStatus.COMPLETED);
        return entity;
    }
}
