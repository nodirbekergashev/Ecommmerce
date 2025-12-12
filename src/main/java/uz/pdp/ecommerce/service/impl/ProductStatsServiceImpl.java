package uz.pdp.ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pdp.ecommerce.dto.product.ProductStatsDto;
import uz.pdp.ecommerce.repository.ProductRepository;
import uz.pdp.ecommerce.service.ProductStatsService;

@Service
@RequiredArgsConstructor
public class ProductStatsServiceImpl implements ProductStatsService {

    private final ProductRepository productRepository;

    @Override
    public ProductStatsDto getStats() {
        return productRepository.getProductStatistics().orElseThrow(()->new RuntimeException("cannot get stats"));
    }
}
