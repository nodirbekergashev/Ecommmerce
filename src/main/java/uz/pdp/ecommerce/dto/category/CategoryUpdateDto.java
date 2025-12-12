package uz.pdp.ecommerce.dto.category;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryUpdateDto {

    private String name;

    private String description;

    private Long parentId;
}
