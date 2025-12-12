package uz.pdp.ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.ecommerce.dto.product.ProductAttributeCreateDto;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.entity.ProductDetail;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.repository.ProductDetailsRepository;
import uz.pdp.ecommerce.repository.ProductRepository;
import uz.pdp.ecommerce.service.ProductDetailsService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductDetailsServiceImpl implements ProductDetailsService {

    private final ProductRepository productRepository;
    private final ProductDetailsRepository detailsRepository;


    @Override
    public List<ProductDetail> findByProductId(Long productId) {
        return detailsRepository.findByProductId(productId);
    }

    @Override
    @Transactional
    public List<ProductDetail> createAttributes(Long productId, List<ProductAttributeCreateDto> attributes) {

        // 1. Fetch the managed Product entity reference efficiently
        // FindById is safer here if we need to guarantee existence.
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        // 2. Map DTOs to transient entities and collect them into a mutable list
        List<ProductDetail> newDetails = attributes.stream()
                .map(attribute -> {
                    ProductDetail detail = new ProductDetail();
                    detail.setProduct(product);
                    detail.setAttributeKey(attribute.getAttributeKey());
                    detail.setAttributeValue(attribute.getAttributeValue());
                    return detail;
                })
                .collect(Collectors.toList()); // ✅ Returns a MUTABLE list (or list-like structure)

        // 3. Explicitly persist the new entities efficiently
        // This inserts the details into the database.
        detailsRepository.saveAll(newDetails);
        return newDetails;
    }


}
