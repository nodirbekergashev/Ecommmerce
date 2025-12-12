package uz.pdp.ecommerce.dto.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import uz.pdp.ecommerce.dto.cart_item.CartItemResponseDto;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartResponseDto {
    private Long id;
    private Long userId;
    private Integer totalItems;
    private BigDecimal totalAmount;
    private List<CartItemResponseDto> items;
}
