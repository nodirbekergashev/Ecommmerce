package uz.pdp.ecommerce.mapper;

import org.mapstruct.*;
import uz.pdp.ecommerce.dto.category.*;
import uz.pdp.ecommerce.entity.Category;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "slug", expression = "java(generateSlug(category.getName()))")
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Category fromCreateDto(CategoryCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "slug", expression = "java(dto.getName() != null ? generateSlug(dto.getName()) : null)")
    void fromUpdateDto(CategoryUpdateDto dto, @MappingTarget Category category);

    @Mapping(target = "parentId", source = "parent.id")
    CategoryResponseDto toResponseDto(Category category);

    List<CategoryResponseDto> toDtoList(List<Category> categories);

    default String generateSlug(String name) {
        if (name == null) return null;
        return name.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}