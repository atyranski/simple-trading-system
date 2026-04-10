package com.atyranski.trading.infrastructure.output.dynamodb.adapter;

import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.domain.model.asset.Asset;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.AssetEntity;
import com.atyranski.trading.infrastructure.output.dynamodb.mapper.AssetEntityMapper;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamoDbAssetAdapter implements AssetPort {

    private final DynamoDbTemplate dynamoDbTemplate;
    private final AssetEntityMapper assetEntityMapper;

    private final LoadingCache<String, Asset> assetCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(Duration.ofSeconds(15))
            .build(this::fetchAsset);

    private Asset fetchAsset(String symbol) {
        final String sortKey = "SYMBOL#" + symbol;
        final Key key = Key.builder()
                .partitionValue(AssetEntity.PK_VALUE)
                .sortValue(sortKey)
                .build();
        return Optional.ofNullable(dynamoDbTemplate.load(key, AssetEntity.class))
                .map(assetEntityMapper::toDomain)
                .orElse(null);
    }

    @Override
    public List<Asset> getAvailableAssets() {
        final QueryEnhancedRequest request = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.keyEqualTo(Key.builder()
                        .partitionValue(AssetEntity.PK_VALUE)
                        .build()))
                .build();
        final PageIterable<AssetEntity> assetEntities = dynamoDbTemplate.query(
                request,
                AssetEntity.class
        );
        final List<Asset> assets = assetEntities.items().stream()
                .map(assetEntityMapper::toDomain)
                .toList();

        assets.forEach(asset -> assetCache.put(asset.getSymbol(), asset));
        return assets;
    }

    @Override
    public Optional<Asset> getAsset(String symbol) {
        return Optional.ofNullable(assetCache.get(symbol));
    }

    @Override
    public void updateAssets(List<Asset> assets) {
        List<AssetEntity> entities = assetEntityMapper.toEntity(assets);
        entities.forEach(dynamoDbTemplate::update);
        assets.forEach(asset -> assetCache.put(asset.getSymbol(), asset));
    }

}
