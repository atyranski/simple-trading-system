package com.atyranski.trading.domain.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Portfolio {

    private String symbol;
    private Long totalQuantity;
    private BigDecimal averagePrice;

}
