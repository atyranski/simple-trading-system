package com.atyranski.trading.application.mapper;

import com.atyranski.trading.domain.model.portfolio.Portfolio;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PortfolioDtoMapperTest {

    private final PortfolioDtoMapper mapper = new PortfolioDtoMapper();

    // --- toDto

    @Test
    void toDto_mapsAllFields() {
        var portfolio = Portfolio.builder()
                .symbol("AAPL")
                .totalQuantity(10L)
                .averagePrice(BigDecimal.valueOf(189.12))
                .build();

        var dto = mapper.toDto(portfolio);

        assertThat(dto.symbol()).isEqualTo("AAPL");
        assertThat(dto.totalQuantity()).isEqualTo(10);
        assertThat(dto.averagePrice()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
    }

}
