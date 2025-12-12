package uz.pdp.ecommerce.mapper;

import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.product.PriceCreateDto;
import uz.pdp.ecommerce.entity.ProductPrice;

import java.time.Instant;

@Component
public class PriceMapper {
    public ProductPrice fromCreateDto(PriceCreateDto price) {
        ProductPrice newPrice = new ProductPrice();
        newPrice.setPrice(price.getPrice());
        newPrice.setComparePrice(price.getComparePrice());
        newPrice.setStartDate(Instant.now());
        newPrice.setActive(true);
        newPrice.setCurrency(price.getCurrency());
        return newPrice;
    }
}
