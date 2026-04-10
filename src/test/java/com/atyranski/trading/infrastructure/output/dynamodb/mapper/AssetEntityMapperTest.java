package com.atyranski.trading.infrastructure.output.dynamodb.mapper;

import com.atyranski.trading.domain.model.asset.Asset;
import com.atyranski.trading.infrastructure.output.dynamodb.entity.AssetEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AssetEntityMapperTest {

    private final AssetEntityMapper mapper = new AssetEntityMapper();

    // --- toDomain

    @Test
    void toDomain_mapsAllFields() {
        var now = Instant.now();
        var entity = new AssetEntity();
        entity.setSymbol("AAPL");
        entity.setName("Apple Inc.");
        entity.setPrice(BigDecimal.valueOf(189.12));
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        var domain = mapper.toDomain(entity);

        assertThat(domain.getSymbol()).isEqualTo("AAPL");
        assertThat(domain.getName()).isEqualTo("Apple Inc.");
        assertThat(domain.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
        assertThat(domain.getCreatedAt()).isEqualTo(now);
        assertThat(domain.getUpdatedAt()).isEqualTo(now);
    }

    // --- toEntity

    @Test
    void toEntity_singleAsset_setsCorrectPKAndSKAndFields() {
        var asset = Asset.builder()
                .symbol("MSFT")
                .name("Microsoft")
                .price(BigDecimal.valueOf(402.33))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        var entity = mapper.toEntity(asset);

        assertThat(entity.getPK()).isEqualTo(AssetEntity.PK_VALUE);
        assertThat(entity.getSK()).isEqualTo("SYMBOL#MSFT");
        assertThat(entity.getSymbol()).isEqualTo("MSFT");
        assertThat(entity.getName()).isEqualTo("Microsoft");
        assertThat(entity.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(402.33));
        assertThat(entity.getEntityType()).isEqualTo("AssetEntity");
    }

    @Test
    void toEntity_list_mapsAllElements() {
        var a1 = Asset.builder().symbol("AAPL").name("Apple").price(BigDecimal.ONE).build();
        var a2 = Asset.builder().symbol("TSLA").name("Tesla").price(BigDecimal.TEN).build();

        var entities = mapper.toEntity(List.of(a1, a2));

        assertThat(entities).hasSize(2);
        assertThat(entities.get(0).getSymbol()).isEqualTo("AAPL");
        assertThat(entities.get(1).getSymbol()).isEqualTo("TSLA");
    }

    @Test
    void roundTrip_toEntityThenToDomain_preservesData() {
        var original = Asset.builder()
                .symbol("TSLA")
                .name("Tesla")
                .price(BigDecimal.valueOf(215.40))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        var entity = mapper.toEntity(original);
        var restored = mapper.toDomain(entity);

        assertThat(restored.getSymbol()).isEqualTo(original.getSymbol());
        assertThat(restored.getName()).isEqualTo(original.getName());
        assertThat(restored.getPrice()).isEqualByComparingTo(original.getPrice());
    }
}
