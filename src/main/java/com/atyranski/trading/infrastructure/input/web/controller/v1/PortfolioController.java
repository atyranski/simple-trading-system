package com.atyranski.trading.infrastructure.input.web.controller.v1;

import com.atyranski.trading.application.port.input.PortfolioService;
import com.atyranski.trading.application.port.input.command.GetPortfolioCommand;
import com.atyranski.trading.application.port.input.dto.PortfolioDto;
import com.atyranski.trading.infrastructure.input.web.service.RateLimiterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(PortfolioController.BASE_PATH)
@RequiredArgsConstructor
@Tag(
        name = "Portfolio",
        description = "Endpoint for user portfolio management."
)
public class PortfolioController {

    public static final String BASE_PATH = "/api/v1/portfolio";

    private final PortfolioService portfolioService;
    private final RateLimiterService rateLimiterService;

    @GetMapping("/{userId}")
    @Operation(
            summary = "Get portfolio for user",
            description = "Returns all assets owned by specified user."
    )
    @ApiResponse(responseCode = "200", description = "List of owned assets.")
    @ApiResponse(responseCode = "400", description = "Missing user ID parameter.")
    @ApiResponse(responseCode = "401", description = "Missing or invalid API key.")
    public ResponseEntity<List<PortfolioDto>> getUserPortfolio(
            @PathVariable(name = "userId") String userId
    ) {
        rateLimiterService.tryConsumeRateLimited();
        final GetPortfolioCommand command = new GetPortfolioCommand(userId);
        return ResponseEntity.ok(portfolioService.getUserPortfolio(command));
    }
}
