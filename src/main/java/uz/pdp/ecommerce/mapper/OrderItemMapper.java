package uz.pdp.ecommerce.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.order_item.OrderItemResponseDto;
import uz.pdp.ecommerce.entity.OrderItem;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.entity.ProductImage;

@Component
public class OrderItemMapper {


    public OrderItemResponseDto toResponseDto(OrderItem orderItem){
        OrderItemResponseDto orderItemResponseDto = new OrderItemResponseDto();
        orderItemResponseDto.setId(orderItem.getId());
        orderItemResponseDto.setProductId(orderItem.getProduct().getId());
        orderItemResponseDto.setProductName(orderItem.getProduct().getName());
        orderItemResponseDto.setImageUrl(productToImageUrl(orderItem.getProduct()));
        orderItemResponseDto.setUnitPrice(orderItem.getUnitPrice());
        orderItemResponseDto.setAmount(orderItem.getAmount());
        orderItemResponseDto.setTotal(orderItem.getTotal());
        orderItemResponseDto.setOrderId(orderItem.getOrder().getId());
        return orderItemResponseDto;
    }


    public String productToImageUrl(Product product) {
        if (product == null || product.getImages() == null || product.getImages().isEmpty()) {
            return null;
        }
        return product.getImages().stream()
                .filter(ProductImage::isPrimary)
                .findFirst()
                .map(ProductImage::getUrl)
                .orElse(product.getImages().getFirst().getUrl());
    }
}