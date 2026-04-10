package com.atyranski.trading.application.mapper;

import com.atyranski.trading.application.port.input.dto.PortfolioDto;
import com.atyranski.trading.domain.model.portfolio.Portfolio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortfolioDtoMapper {

    public PortfolioDto toDto(Portfolio domain) {
        return PortfolioDto.builder()
                .symbol(domain.getSymbol())
                .totalQuantity(domain.getTotalQuantity())
                .averagePrice(domain.getAveragePrice())
                .build();
    }

}
