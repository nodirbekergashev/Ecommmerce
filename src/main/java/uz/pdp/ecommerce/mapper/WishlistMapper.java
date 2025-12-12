package uz.pdp.ecommerce.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.wishlist.WishlistResponseDto;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.entity.Wishlist;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WishlistMapper {

    public WishlistResponseDto toDto(Wishlist wishlist) {
        Set<Long> productIds = wishlist.getProducts().stream()
                .map(Product::getId)
                .collect(Collectors.toSet());

        return WishlistResponseDto.builder()
                .id(wishlist.getId())
                .userId(wishlist.getUser().getId())
                .productIds(productIds)
                .build();
    }
}
