package uz.pdp.ecommerce.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.ecommerce.dto.address.AddressCreateDto;
import uz.pdp.ecommerce.dto.order.OrderResponseDto;
import uz.pdp.ecommerce.exception_handler.ErrorResponse;
import uz.pdp.ecommerce.service.OrderService;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Order management for user")
public class OrderController {

    private final OrderService orderService;

    @Operation(
            summary = "Create new order",
            description = "Creates a new order in the system with basic information."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order successfully created",
                    content = @Content(schema = @Schema(implementation = OrderResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid order data or validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @RequestParam(name = "userId") Long userId,
            @RequestBody AddressCreateDto address
    ) {
        OrderResponseDto newOrder = orderService.createOrder(userId, address);
        return new ResponseEntity<>(newOrder, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Get order by ID",
            description = "Retrieves detailed information about a specific order."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order details retrieved successfully",
                    content = @Content(schema = @Schema(implementation = OrderResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Order not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Long orderId) {
        OrderResponseDto order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/history")
    public ResponseEntity<Page<OrderResponseDto>> getOrderHistoryForUser(
            @RequestParam(name = "userId") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<OrderResponseDto> history = orderService.getOrderHistoryForUser(userId, page, size);
        return ResponseEntity.ok(history);
    }

    @Operation(
            summary = "Cancel order",
            description = "Cancel order with provided reason."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order canceled successfully",
                    content = @Content(schema = @Schema(implementation = OrderResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Order not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponseDto> cancelOrder(
            @PathVariable Long orderId,
            @RequestParam(name = "reason") String reason
    ) {
        OrderResponseDto canceledOrder = orderService.cancelOrder(orderId, reason);
        return ResponseEntity.ok(canceledOrder);
    }
}
