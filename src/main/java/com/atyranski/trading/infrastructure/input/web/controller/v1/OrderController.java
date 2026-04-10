package com.atyranski.trading.infrastructure.input.web.controller.v1;

import com.atyranski.trading.application.port.input.OrderService;
import com.atyranski.trading.application.port.input.command.PlaceOrderCommand;
import com.atyranski.trading.application.port.input.command.UpdateOrderCommand;
import com.atyranski.trading.application.port.input.response.OrderResult;
import com.atyranski.trading.infrastructure.input.web.service.RateLimiterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(OrderController.BASE_PATH)
@RequiredArgsConstructor
@Tag(
        name = "Orders",
        description = "Endpoint for user orders management."
)
public class OrderController {

    public static final String BASE_PATH = "/api/v1/orders";

    private final OrderService orderService;
    private final RateLimiterService rateLimiterService;

    @PostMapping
    @Operation(
            summary = "Place a buy order request",
            description = "Accepts and executes user requests for the purchase of selected assets."
    )
    @ApiResponse(responseCode = "200", description = "Buy order has been recorded in the system.")
    @ApiResponse(responseCode = "400", description = "Order request validation failed.")
    @ApiResponse(responseCode = "401", description = "Missing or invalid API key.")
    public ResponseEntity<OrderResult> placeOrder(
            @Valid @RequestBody PlaceOrderCommand command
    ) {
        rateLimiterService.tryConsumeRateLimited();
        return ResponseEntity.ok(orderService.placeOrder(command));
    }

    @PutMapping
    @Operation(
            summary = "Update order request",
            description = "Modify status for specified order."
    )
    @ApiResponse(responseCode = "200", description = "Status has been successfully updated.")
    @ApiResponse(responseCode = "400", description = "Update request validation failed.")
    @ApiResponse(responseCode = "401", description = "Missing or invalid API key.")
    @ApiResponse(responseCode = "404", description = "There is no such order for specified arguments.")
    public ResponseEntity<OrderResult> completeOrder(
            @Valid @RequestBody UpdateOrderCommand command
    ) {
        rateLimiterService.tryConsumeRateLimited();
        return ResponseEntity.ok(orderService.updateOrder(command));
    }

}
