package uz.pdp.ecommerce.dto.category;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryCreateDto {
    private String name;
    private String description;
    private Long parentId;
}
