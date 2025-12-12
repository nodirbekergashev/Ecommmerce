package uz.pdp.ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pdp.ecommerce.dto.wishlist.WishlistRequestDto;
import uz.pdp.ecommerce.dto.wishlist.WishlistResponseDto;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.entity.User;
import uz.pdp.ecommerce.entity.Wishlist;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.mapper.WishlistMapper;
import uz.pdp.ecommerce.repository.ProductRepository;
import uz.pdp.ecommerce.repository.UserRepository;
import uz.pdp.ecommerce.repository.WishlistRepository;
import uz.pdp.ecommerce.service.WishlistService;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {
    private final WishlistMapper mapper;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WishlistRepository repository;


    @Override
    public WishlistResponseDto addProductToWishlist(WishlistRequestDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + dto.getUserId()));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + dto.getProductId()));

        Wishlist wishlist = repository.findByUserId(dto.getUserId())
                .orElseGet(() -> {
                    Wishlist newWishlist = new Wishlist();
                    newWishlist.setUser(user);
                    return newWishlist;
                });

        wishlist.getProducts().add(product);
        repository.save(wishlist);
        return mapper.toDto(wishlist);
    }

    @Override
    public WishlistResponseDto removeProductFromWishlist(WishlistRequestDto dto) {
        Wishlist wishlist = repository.findByUserId(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist cannot found for userId: " + dto.getUserId()));
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product cannot found for productId: " + dto.getProductId()));
        
        wishlist.getProducts().remove(product);
        repository.save(wishlist);
        return mapper.toDto(wishlist);
    }

    @Override
    public WishlistResponseDto getWishlistByUserId(Long userId) {
        Wishlist wishlist = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist cannot found for userId: " + userId));
        return mapper.toDto(wishlist);
    }

    @Override
    public void clearWishlist(Long userId) {
        Wishlist wishlist = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist cannot found for userId: " + userId));
        wishlist.setProducts(new HashSet<>());
        repository.save(wishlist);
    }
}
