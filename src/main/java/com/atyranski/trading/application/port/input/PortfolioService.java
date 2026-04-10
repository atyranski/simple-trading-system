package com.atyranski.trading.application.port.input;

import com.atyranski.trading.application.port.input.command.GetPortfolioCommand;
import com.atyranski.trading.application.port.input.dto.PortfolioDto;

import java.util.List;

public interface PortfolioService {

    List<PortfolioDto> getUserPortfolio(GetPortfolioCommand command);

}
