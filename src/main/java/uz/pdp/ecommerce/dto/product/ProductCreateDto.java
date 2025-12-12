package uz.pdp.ecommerce.dto.product;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.ecommerce.common.enums.ProductStatus;

import java.util.List;


@Data
public class ProductCreateDto {

    private Long userId;

    @NotBlank(message = "Product name is required")
    @Size(min = 3, max = 255)
    private String name;

    @NotNull @Min(1)
    private Long categoryId;

    @NotNull @Min(0)
    private Integer stockQuantity;

    @NotNull
    private ProductStatus status;

    private PriceCreateDto price;

    private List<ProductAttributeCreateDto> attributes;
}
