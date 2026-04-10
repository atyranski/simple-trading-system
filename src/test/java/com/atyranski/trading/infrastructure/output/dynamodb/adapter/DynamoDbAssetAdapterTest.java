package com.atyranski.trading.infrastructure.output.dynamodb.adapter;

import com.atyranski.trading.domain.model.asset.Asset;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.AssetEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.mapper.AssetEntityMapper;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamoDbAssetAdapterTest {

    @Mock
    private DynamoDbTemplate dynamoDbTemplate;

    @Mock
    private AssetEntityMapper assetEntityMapper;

    @InjectMocks
    private DynamoDbAssetAdapter adapter;

    // --- getAvailableAssets

    @Test
    void getAvailableAssets_noItems_returnsEmptyList() {
        mockQuery(List.of());

        var result = adapter.getAvailableAssets();

        assertThat(result).isEmpty();
    }


    @Test
    void getAvailableAssets_returnsMappedAssets() {
        var assetEntity = assetEntity("AAPL", BigDecimal.valueOf(189.12));
        mockQuery(List.of(assetEntity));
        when(assetEntityMapper.toDomain(assetEntity)).thenReturn(asset("AAPL", BigDecimal.valueOf(189.12)));

        var result = adapter.getAvailableAssets();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getSymbol()).isEqualTo("AAPL");
        assertThat(result.getFirst().getPrice()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
    }

    @Test
    void getAvailableAssets_populatesCache_subsequentGetAssetDoesNotHitDynamo() {
        var assetEntity = assetEntity("AAPL", BigDecimal.valueOf(189.12));
        var assetDomain = asset("AAPL", BigDecimal.valueOf(189.12));
        mockQuery(List.of(assetEntity));
        when(assetEntityMapper.toDomain(assetEntity)).thenReturn(assetDomain);

        adapter.getAvailableAssets();
        var cached = adapter.getAsset("AAPL");

        assertThat(cached).isPresent();
        assertThat(cached.get().getSymbol()).isEqualTo("AAPL");
        verify(dynamoDbTemplate, never()).load(any(Key.class), eq(AssetEntity.class));
    }

    // --- getAsset

    @Test
    void getAsset_cacheMissExistingSymbol_loadsFromDynamoAndReturnsAsset() {
        var e = assetEntity("TSLA", BigDecimal.valueOf(215.40));
        when(dynamoDbTemplate.load(any(Key.class), eq(AssetEntity.class))).thenReturn(e);
        when(assetEntityMapper.toDomain(e)).thenReturn(asset("TSLA", BigDecimal.valueOf(215.40)));

        var result = adapter.getAsset("TSLA");

        assertThat(result).isPresent();
        assertThat(result.get().getSymbol()).isEqualTo("TSLA");
        verify(dynamoDbTemplate).load(any(Key.class), eq(AssetEntity.class));
    }

    @Test
    void getAsset_cacheMissUnknownSymbol_returnsEmpty() {
        when(dynamoDbTemplate.load(any(Key.class), eq(AssetEntity.class))).thenReturn(null);

        var result = adapter.getAsset("UNKNOWN");

        assertThat(result).isEmpty();
    }

    @Test
    void getAsset_secondCallForSameSymbol_usesCache() {
        var e = assetEntity("MSFT", BigDecimal.valueOf(402.33));
        when(dynamoDbTemplate.load(any(Key.class), eq(AssetEntity.class))).thenReturn(e);
        when(assetEntityMapper.toDomain(e)).thenReturn(asset("MSFT", BigDecimal.valueOf(402.33)));

        adapter.getAsset("MSFT");
        adapter.getAsset("MSFT");

        // loader called exactly once — second call is served from cache
        verify(dynamoDbTemplate, times(1)).load(any(Key.class), eq(AssetEntity.class));
    }

    // --- updateAssets

    @Test
    void updateAssets_callsDynamoUpdateForEachEntity() {
        var appleDomain = asset("AAPL", BigDecimal.valueOf(189.12));
        var microsoftDomain = asset("MSFT", BigDecimal.valueOf(402.33));
        var appleEntity = assetEntity("AAPL", BigDecimal.valueOf(189.12));
        var microsoftEntity = assetEntity("MSFT", BigDecimal.valueOf(402.33));
        when(assetEntityMapper.toEntity(List.of(appleDomain, microsoftDomain)))
                .thenReturn(List.of(appleEntity, microsoftEntity));

        adapter.updateAssets(List.of(appleDomain, microsoftDomain));

        verify(dynamoDbTemplate).update(appleEntity);
        verify(dynamoDbTemplate).update(microsoftEntity);
    }

    @Test
    void updateAssets_warmsCache_subsequentGetAssetDoesNotHitDynamo() {
        var a = asset("AAPL", BigDecimal.valueOf(200.00));
        var e = assetEntity("AAPL", BigDecimal.valueOf(200.00));
        when(assetEntityMapper.toEntity(List.of(a))).thenReturn(List.of(e));

        adapter.updateAssets(List.of(a));
        var result = adapter.getAsset("AAPL");

        assertThat(result).isPresent();
        assertThat(result.get().getPrice()).isEqualByComparingTo(BigDecimal.valueOf(200.00));
        verify(dynamoDbTemplate, never()).load(any(Key.class), eq(AssetEntity.class));
    }

    // --- helpers

    @SuppressWarnings("unchecked")
    private void mockQuery(List<AssetEntity> entities) {
        PageIterable<AssetEntity> pageIterable = mock(PageIterable.class);
        when(pageIterable.items()).thenReturn(entities::iterator);
        when(dynamoDbTemplate.query(
                any(QueryEnhancedRequest.class),
                eq(AssetEntity.class)
        )).thenReturn(pageIterable);
    }

    private AssetEntity assetEntity(String symbol, BigDecimal price) {
        var e = new AssetEntity();
        e.setSymbol(symbol);
        e.setPrice(price);
        return e;
    }

    private Asset asset(String symbol, BigDecimal price) {
        return Asset.builder().symbol(symbol).price(price).build();
    }
}
