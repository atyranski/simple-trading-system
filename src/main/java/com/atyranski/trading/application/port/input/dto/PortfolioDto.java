package com.atyranski.trading.application.port.input.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PortfolioDto(
        String symbol,
        Long totalQuantity,
        BigDecimal averagePrice
) {}
