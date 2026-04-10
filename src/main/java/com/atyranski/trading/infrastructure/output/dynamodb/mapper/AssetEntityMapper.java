package com.atyranski.trading.infrastructure.output.dynamodb.mapper;

import com.atyranski.trading.domain.model.asset.Asset;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.AssetEntity;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetEntityMapper {

    public Asset toDomain(@NotNull AssetEntity entity) {
        Asset asset = new Asset();
        asset.setSymbol(entity.getSymbol());
        asset.setName(entity.getName());
        asset.setPrice(entity.getPrice());
        asset.setCreatedAt(entity.getCreatedAt());
        asset.setUpdatedAt(entity.getUpdatedAt());
        return asset;
    }

    public List<AssetEntity> toEntity(@NotNull List<Asset> assets) {
        return assets.stream().map(this::toEntity).toList();
    }

    public AssetEntity toEntity(@NotNull Asset domain) {
        AssetEntity entity = new AssetEntity();
        entity.setPK(AssetEntity.PK_VALUE);
        entity.setSK(AssetEntity.SK_FORMAT.replace("{symbol}", domain.getSymbol()));
        entity.setEntityType(AssetEntity.class.getSimpleName());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        entity.setSymbol(domain.getSymbol());
        entity.setName(domain.getName());
        entity.setPrice(domain.getPrice());
        return entity;
    }
}
