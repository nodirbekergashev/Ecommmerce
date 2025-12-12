package uz.pdp.ecommerce.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.ecommerce.dto.cart.CartResponseDto;
import uz.pdp.ecommerce.dto.cart_item.CartItemCreateDto;
import uz.pdp.ecommerce.dto.cart_item.CartItemUpdateDto;
import uz.pdp.ecommerce.exception_handler.ErrorResponse;
import uz.pdp.ecommerce.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/v1/carts")
@RequiredArgsConstructor
@Tag(name = "Shopping Cart Management", description = "API endpoints for managing shopping cart operations including adding, updating, and removing items")
public class CartController {

    private final CartService cartService;

    @Operation(
            summary = "Get shopping cart by user ID",
            description = "Retrieves detailed information about a specific user's shopping cart including cart items, quantities, prices, and total amount."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully",
                    content = @Content(schema = @Schema(implementation = CartResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required to access this resource",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions to access this user's cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User or cart not found with the provided ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error while processing the request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{userId}")
    public ResponseEntity<CartResponseDto> getCartByUserId(
            @Parameter(description = "Unique identifier of the user", required = true, example = "123")
            @PathVariable Long userId) {
        CartResponseDto cart = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cart);
    }

    @Operation(
            summary = "Add product to shopping cart",
            description = "Adds a new product item to the user's shopping cart. If the product already exists, increments the quantity."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product added to cart successfully",
                    content = @Content(schema = @Schema(implementation = CartResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data or validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required to modify cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Not authorized to modify this user's cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User, cart, or product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Product stock insufficient for requested quantity",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Product unavailable or out of stock",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{userId}/items")
    public ResponseEntity<CartResponseDto> addToCart(
            @Parameter(description = "Unique identifier of the user", required = true, example = "123")
            @PathVariable Long userId,
            @Parameter(description = "Cart item creation data including product ID and quantity", required = true)
            @Valid @RequestBody CartItemCreateDto dto) {
        CartResponseDto updatedCart = cartService.addToCart(userId, dto);
        return ResponseEntity.ok(updatedCart);
    }

    @Operation(
            summary = "Update cart item quantity",
            description = "Updates the quantity of a specific product in the user's shopping cart. Set quantity to 0 to remove the item."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart item updated successfully",
                    content = @Content(schema = @Schema(implementation = CartResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid quantity value or request data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required to update cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this user's cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cart item or product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Requested quantity exceeds available stock",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Cannot update quantity below minimum allowed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartResponseDto> updateCartItem(
            @Parameter(description = "Unique identifier of the user", required = true, example = "123")
            @PathVariable Long userId,
            @Parameter(description = "Unique identifier of the product to update", required = true, example = "456")
            @PathVariable Long productId,
            @Parameter(description = "Updated cart item data including new quantity", required = true)
            @Valid @RequestBody CartItemUpdateDto dto) {
        CartResponseDto updatedCart = cartService.updateCartItem(userId, productId, dto);
        return ResponseEntity.ok(updatedCart);
    }

    @Operation(
            summary = "Remove product from cart",
            description = "Completely removes a specific product from the user's shopping cart regardless of quantity."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product removed from cart successfully",
                    content = @Content(schema = @Schema(implementation = CartResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required to modify cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Not authorized to modify this user's cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cart item not found for the specified product",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error while removing item",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartResponseDto> removeFromCart(
            @Parameter(description = "Unique identifier of the user", required = true, example = "123")
            @PathVariable Long userId,
            @Parameter(description = "Unique identifier of the product to remove", required = true, example = "456")
            @PathVariable Long productId) {
        CartResponseDto updatedCart = cartService.removeFromCart(userId, productId);
        return ResponseEntity.ok(updatedCart);
    }

    @Operation(
            summary = "Clear all items from cart",
            description = "Removes all products from the user's shopping cart, resulting in an empty cart. Requires USER role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cart cleared successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required - User role needed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - USER role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cart not found for the specified user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error while clearing cart",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearCart(
            @Parameter(description = "Unique identifier of the user", required = true, example = "123")
            @PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}