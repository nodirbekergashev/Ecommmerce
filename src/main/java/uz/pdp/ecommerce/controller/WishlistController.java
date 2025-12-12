package uz.pdp.ecommerce.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.ecommerce.dto.wishlist.WishlistRequestDto;
import uz.pdp.ecommerce.dto.wishlist.WishlistResponseDto;
import uz.pdp.ecommerce.service.WishlistService;

@RestController
@RequestMapping("/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "APIs for managing wishlists")
public class WishlistController {

    private final WishlistService wishlistService;

    @Operation(summary = "Add product to wishlist", description = "Adds a product to the user's wishlist.")
    @PostMapping("/add")
    public ResponseEntity<WishlistResponseDto> addProductToWishlist(@Valid @RequestBody WishlistRequestDto requestDto) {
        WishlistResponseDto responseDto = wishlistService.addProductToWishlist(requestDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Remove product from wishlist", description = "Removes a product from the user's wishlist.")
    @DeleteMapping("/remove")
    public ResponseEntity<WishlistResponseDto> removeProductFromWishlist(@Valid @RequestBody WishlistRequestDto requestDto) {
        WishlistResponseDto responseDto = wishlistService.removeProductFromWishlist(requestDto);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Get wishlist by user ID", description = "Retrieves the wishlist for a given user.")
    @GetMapping("/{userId}")
    public ResponseEntity<WishlistResponseDto> getWishlistByUserId(@PathVariable Long userId) {
        WishlistResponseDto responseDto = wishlistService.getWishlistByUserId(userId);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Clear wishlist", description = "Clears all items from a user's wishlist.")
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<Void> clearWishlist(@PathVariable Long userId) {
        wishlistService.clearWishlist(userId);
        return ResponseEntity.noContent().build();
    }
}
