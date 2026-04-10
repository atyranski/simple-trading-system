package com.atyranski.trading.application.port.input.command;

import jakarta.validation.constraints.NotBlank;

public record GetPortfolioCommand(
        @NotBlank(message = "The 'userId' parameter is required for getting portfolio.") 
        String userId
) {}
