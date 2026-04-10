package com.atyranski.trading.application.service;

import com.atyranski.trading.application.mapper.PortfolioDtoMapper;
import com.atyranski.trading.application.port.input.PortfolioService;
import com.atyranski.trading.application.port.input.command.GetPortfolioCommand;
import com.atyranski.trading.application.port.input.dto.PortfolioDto;
import com.atyranski.trading.application.port.output.PortfolioPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortfolioManagementService implements PortfolioService {

    private final PortfolioPort portfolioPort;
    private final PortfolioDtoMapper portfolioDtoMapper;

    @Override
    public List<PortfolioDto> getUserPortfolio(@Valid GetPortfolioCommand command) {
        return portfolioPort.getUserPortfolio(command.userId()).stream()
                .map(portfolioDtoMapper::toDto)
                .toList();
    }

}
