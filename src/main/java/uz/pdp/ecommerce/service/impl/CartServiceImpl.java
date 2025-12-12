package uz.pdp.ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.ecommerce.dto.cart.CartResponseDto;
import uz.pdp.ecommerce.dto.cart_item.CartItemCreateDto;
import uz.pdp.ecommerce.dto.cart_item.CartItemUpdateDto;
import uz.pdp.ecommerce.entity.Cart;
import uz.pdp.ecommerce.entity.CartItem;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.mapper.CartMapper;
import uz.pdp.ecommerce.repository.CartRepository;
import uz.pdp.ecommerce.repository.UserRepository;
import uz.pdp.ecommerce.service.CartService;
import uz.pdp.ecommerce.service.ProductService;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductService productService;
    private final CartMapper cartMapper;

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(userRepository.getReferenceById(userId));
                    return cartRepository.save(newCart);
                });
    }

    @Override
    @Transactional
    public CartResponseDto createCart(Long userId) {
        Cart newCart = new Cart();
        newCart.setUser(userRepository.getReferenceById(userId));
        cartRepository.save(newCart);
        return cartMapper.toDto(newCart);
    }

    @Override
    public Cart getCart(Long userId) {
        return cartRepository.findCartByUserId(userId).orElseThrow(()-> new ResourceNotFoundException("Cart not found"));
    }

    @Override
    public CartResponseDto getCartByUserId(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return cartMapper.toDto(cart);
    }

    @Override
    @Transactional
    public CartResponseDto addToCart(Long userId, CartItemCreateDto dto) {
        Cart cart = getOrCreateCart(userId);
        Product product = productService.findById(dto.getProductId());

        if (product.getStockQuantity() < dto.getAmount()) {
            throw new IllegalStateException("Not enough stock");
        }

        cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(dto.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> {
                            int newQty = item.getQuantity() + dto.getAmount();
                            if (product.getStockQuantity() < newQty) {
                                throw new IllegalStateException("Not enough stock");
                            }
                            item.setQuantity(newQty);
                        },
                        () -> {
                            CartItem newItem = new CartItem();
                            newItem.setCart(cart);
                            newItem.setProduct(product);
                            newItem.setQuantity(dto.getAmount());
                            cart.getItems().add(newItem);
                        }
                );

        return cartMapper.toDto(cartRepository.save(cart));
    }

    @Override
    public CartResponseDto updateCartItem(Long userId, Long productId, CartItemUpdateDto dto) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not in cart"));

        if (dto.getAmount() <= 0) {
            cart.getItems().remove(item);
        } else {
            if (item.getProduct().getStockQuantity() < dto.getAmount()) {
                throw new IllegalStateException("Not enough stock");
            }
            item.setQuantity(dto.getAmount());
        }

        return cartMapper.toDto(cartRepository.save(cart));
    }

    @Override
    public CartResponseDto removeFromCart(Long userId, Long productId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));
        return cartMapper.toDto(cartRepository.save(cart));
    }

    @Override
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}