package uz.pdp.ecommerce.service;

import uz.pdp.ecommerce.dto.product.ProductAttributeCreateDto;
import uz.pdp.ecommerce.entity.ProductDetail;

import java.util.List;

public interface ProductDetailsService {
    List<ProductDetail> findByProductId(Long productId);
    List<ProductDetail> createAttributes(Long productId, List<ProductAttributeCreateDto> attributes);
}
