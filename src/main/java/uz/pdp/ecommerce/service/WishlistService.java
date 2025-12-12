package uz.pdp.ecommerce.service;

import uz.pdp.ecommerce.dto.wishlist.WishlistRequestDto;
import uz.pdp.ecommerce.dto.wishlist.WishlistResponseDto;

import java.util.Set;

public interface WishlistService {
    WishlistResponseDto addProductToWishlist(WishlistRequestDto requestDto);
    WishlistResponseDto removeProductFromWishlist(WishlistRequestDto requestDto);
    WishlistResponseDto getWishlistByUserId(Long userId);
    void clearWishlist(Long userId);

}
