package uz.pdp.ecommerce.service;

import uz.pdp.ecommerce.dto.product.PriceCreateDto;
import uz.pdp.ecommerce.dto.product.PriceUpdateDto;
import uz.pdp.ecommerce.entity.Product;

import java.math.BigDecimal;

public interface ProductPriceService {

    Product addPrice(PriceCreateDto priceCreateDto);

    void updateCurrentPrice(PriceUpdateDto priceUpdateDto);
}
