package com.atyranski.trading.application.port.output;

import com.atyranski.trading.domain.model.portfolio.Portfolio;

import java.util.List;

public interface PortfolioPort {

    List<Portfolio> getUserPortfolio(String userId);

}
