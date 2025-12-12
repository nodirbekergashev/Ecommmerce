package uz.pdp.ecommerce.service;

import org.springframework.stereotype.Service;
import uz.pdp.ecommerce.dto.cart.CartResponseDto;
import uz.pdp.ecommerce.dto.cart_item.CartItemCreateDto;
import uz.pdp.ecommerce.dto.cart_item.CartItemUpdateDto;
import uz.pdp.ecommerce.entity.Cart;

import java.util.Optional;

@Service
public interface CartService {

    CartResponseDto createCart(Long userId);

    Cart getCart(Long userId);

    CartResponseDto getCartByUserId(Long userId);

    CartResponseDto addToCart(Long userId, CartItemCreateDto dto);

    CartResponseDto updateCartItem(Long userId, Long productId, CartItemUpdateDto dto);

    CartResponseDto removeFromCart(Long userId, Long productId);


    void clearCart(Long userId);
}
