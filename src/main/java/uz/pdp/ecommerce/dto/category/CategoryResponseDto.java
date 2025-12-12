package uz.pdp.ecommerce.dto.category;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CategoryResponseDto {

    private Long id;

    private String name;

    private String slug;

    private String description;

    private Long parentId;

    private int childrenCount;

    List<CategoryResponseDto> subCategories;
}
