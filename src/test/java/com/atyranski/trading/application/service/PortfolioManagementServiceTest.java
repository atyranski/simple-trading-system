package com.atyranski.trading.application.service;

import com.atyranski.trading.application.mapper.PortfolioDtoMapper;
import com.atyranski.trading.application.port.input.command.GetPortfolioCommand;
import com.atyranski.trading.application.port.output.PortfolioPort;
import com.atyranski.trading.domain.model.portfolio.Portfolio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioManagementServiceTest {

    @Mock
    private PortfolioPort portfolioPort;

    private PortfolioManagementService service;

    @BeforeEach
    void setUp() {
        service = new PortfolioManagementService(portfolioPort, new PortfolioDtoMapper());
    }

    // --- getUserPortfolio

    @Test
    void getUserPortfolio_delegatesToPortAndReturnsResult() {
        var portfolio = Portfolio.builder()
                .symbol("AAPL")
                .totalQuantity(10L)
                .averagePrice(BigDecimal.valueOf(185.50))
                .build();
        when(portfolioPort.getUserPortfolio("user-1")).thenReturn(List.of(portfolio));

        var result = service.getUserPortfolio(new GetPortfolioCommand("user-1"));

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().symbol()).isEqualTo("AAPL");
        assertThat(result.getFirst().totalQuantity()).isEqualTo(10L);
        verify(portfolioPort).getUserPortfolio("user-1");
    }

    @Test
    void getUserPortfolio_noHoldings_returnsEmptyList() {
        when(portfolioPort.getUserPortfolio("user-2")).thenReturn(List.of());

        var result = service.getUserPortfolio(new GetPortfolioCommand("user-2"));

        assertThat(result).isEmpty();
        verify(portfolioPort).getUserPortfolio("user-2");
    }
}
