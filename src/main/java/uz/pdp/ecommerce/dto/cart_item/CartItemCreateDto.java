package uz.pdp.ecommerce.dto.cart_item;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemCreateDto {
    private Long productId;
    private int amount;
}
