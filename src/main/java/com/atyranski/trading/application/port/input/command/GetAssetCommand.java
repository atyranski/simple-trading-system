package com.atyranski.trading.application.port.input.command;

import jakarta.validation.constraints.NotBlank;

public record GetAssetCommand(
        @NotBlank(message = "The 'symbol' parameter is required for getting asset.") 
        String symbol
) {}
