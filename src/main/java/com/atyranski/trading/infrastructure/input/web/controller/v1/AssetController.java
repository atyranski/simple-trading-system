package com.atyranski.trading.infrastructure.input.web.controller.v1;

import com.atyranski.trading.application.port.input.AssetService;
import com.atyranski.trading.application.port.input.command.GetAssetCommand;
import com.atyranski.trading.application.port.input.dto.AssetDto;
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
@RequestMapping(AssetController.BASE_PATH)
@RequiredArgsConstructor
@Tag(
        name = "Assets",
        description = "Endpoint for trading assets management."
)
public class AssetController {

    public static final String BASE_PATH = "/api/v1/assets";

    private final AssetService assetService;
    private final RateLimiterService rateLimiterService;

    @GetMapping
    @Operation(
            summary = "List all available assets",
            description = "Returns a list of all available assets in the system with their current price."
    )
    @ApiResponse(responseCode = "200", description = "List of assets.")
    @ApiResponse(responseCode = "401", description = "Missing or invalid API key.")
    public ResponseEntity<List<AssetDto>> getAllAssets() {
        rateLimiterService.tryConsumeRateLimited();
        return ResponseEntity.ok(assetService.getAllAssets());
    }

    @GetMapping("/{symbol}")
    @Operation(
            summary = "Get asset by 'symbol' key",
            description = "Returns single existing asset by it's 'symbol' key."
    )
    @ApiResponse(responseCode = "200", description = "Asset with specified 'symbol' key.")
    @ApiResponse(responseCode = "400", description = "Missing or empty 'symbol' key.")
    @ApiResponse(responseCode = "401", description = "Missing or invalid API key.")
    @ApiResponse(responseCode = "404", description = "There is no asset with specified 'symbol' key.")
    public ResponseEntity<AssetDto> getAssetBySymbol(
            @PathVariable(name = "symbol") String symbol
    ) {
        rateLimiterService.tryConsumeRateLimited();
        final GetAssetCommand command = new GetAssetCommand(symbol);
        return ResponseEntity.ok(assetService.getAsset(command));
    }
}
