package uz.pdp.ecommerce.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.pdp.ecommerce.dto.category.CategoryCreateDto;
import uz.pdp.ecommerce.dto.category.CategoryResponseDto;
import uz.pdp.ecommerce.dto.category.CategoryUpdateDto;
import uz.pdp.ecommerce.dto.category.CategoryWithBreadcrumbDto;
import uz.pdp.ecommerce.dto.product.ProductResponseDto;

import java.util.List;

public interface CategoryService {
    CategoryResponseDto save(CategoryCreateDto dto);
    CategoryResponseDto update(Long id, CategoryUpdateDto dto);
    void delete(Long id);
    CategoryResponseDto getById(Long id);
    List<CategoryResponseDto> getAll();

    List<CategoryResponseDto> getAllByParentId(Long id);

    // In CategoryService interface
    List<CategoryResponseDto> getRootCategories();
    List<CategoryResponseDto> getRootCategoriesWithChildren(); // full tree
    CategoryWithBreadcrumbDto getByIdWithBreadcrumb(Long id);

    Page<ProductResponseDto> getProductsByCategory(Long categoryId, Pageable pageable);
}

