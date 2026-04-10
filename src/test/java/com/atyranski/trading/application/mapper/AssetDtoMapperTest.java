package com.atyranski.trading.application.mapper;

import com.atyranski.trading.domain.model.asset.Asset;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AssetDtoMapperTest {

    private final AssetDtoMapper mapper = new AssetDtoMapper();

    // --- toDto

    @Test
    void toDto_mapsAllFields() {
        var asset = Asset.builder()
                .symbol("AAPL")
                .name("Apple Inc.")
                .price(BigDecimal.valueOf(189.12))
                .build();

        var dto = mapper.toDto(asset);

        assertThat(dto.symbol()).isEqualTo("AAPL");
        assertThat(dto.name()).isEqualTo("Apple Inc.");
        assertThat(dto.price()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
    }
}
