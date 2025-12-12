package uz.pdp.ecommerce.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import uz.pdp.ecommerce.dto.category.CategoryCreateDto;
import uz.pdp.ecommerce.dto.category.CategoryResponseDto;
import uz.pdp.ecommerce.dto.category.CategoryUpdateDto;
import uz.pdp.ecommerce.dto.category.CategoryWithBreadcrumbDto;
import uz.pdp.ecommerce.dto.product.ProductResponseDto;
import uz.pdp.ecommerce.entity.Category;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.mapper.CategoryMapper;
import uz.pdp.ecommerce.repository.CategoryRepository;
import uz.pdp.ecommerce.service.CategoryService;
import uz.pdp.ecommerce.service.ProductService;

import java.util.ArrayList;
import java.util.List;

// Replace your entire CategoryServiceImpl with this:
@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;
    private final ProductService productService;


    @Override
    public CategoryResponseDto save(CategoryCreateDto dto) {
        Category category = mapper.fromCreateDto(dto);

        if (dto.getParentId() != null) {
            Category parent = repository.findById(dto.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));
            category.setParent(parent);
            validateNoCycle(category, parent);
        }

        validateUniqueSlug(null, category.getSlug());
        Category saved = repository.save(category);
        return mapper.toResponseDto(saved);
    }

    @Override
    public CategoryResponseDto update(Long id, CategoryUpdateDto dto) {
        Category category = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String newSlug = category.getSlug();
        if (dto.getName() != null) {
            newSlug = mapper.generateSlug(dto.getName());
        }
        validateUniqueSlug(id, newSlug);

        mapper.fromUpdateDto(dto, category);

        if (dto.getParentId() != null) {
            if (id.equals(dto.getParentId())) {
                throw new IllegalArgumentException("Category cannot be its own parent");
            }
            Category parent = repository.findById(dto.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));
            category.setParent(parent);
            validateNoCycle(category, parent);
        } else if (dto.getParentId() == null) {
            category.setParent(null);
        }

        Category saved = repository.save(category);
        return mapper.toResponseDto(saved);
    }

    @Override
    public void delete(Long id) {
        Category category = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getChildren().isEmpty()) {
            throw new IllegalStateException("Cannot delete category with subcategories");
        }
        if (productService.countByCategoryId(id) > 0) {
            throw new IllegalStateException("Cannot delete category with products");
        }
        repository.delete(category);
    }

    @Override
    public CategoryResponseDto getById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    @Override
    public List<CategoryResponseDto> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponseDto)
                .toList();
    }

    @Override
    public List<CategoryResponseDto> getAllByParentId(Long id) {
        return repository.findAllByParentId(id).stream()
                .map(mapper::toResponseDto)
                .toList();
    }

    @Override
    public List<CategoryResponseDto> getRootCategories() {
        return repository.findAllByParentIsNull().stream()
                .map(mapper::toResponseDto)
                .toList();
    }

    @Override
    public List<CategoryResponseDto> getRootCategoriesWithChildren() {
        return repository.findAllByParentIsNull().stream()
                .map(this::buildCategoryTree)
                .toList();
    }

    private CategoryResponseDto buildCategoryTree(Category category) {
        CategoryResponseDto dto = mapper.toResponseDto(category);
        if (!category.getChildren().isEmpty()) {
            List<CategoryResponseDto> children = category.getChildren().stream()
                    .map(this::buildCategoryTree)
                    .toList();
            dto.setSubCategories(children);
        }
        return dto;
    }

    @Override
    public CategoryWithBreadcrumbDto getByIdWithBreadcrumb(Long id) {
        Category category = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        List<CategoryResponseDto> breadcrumb = new ArrayList<>();
        Category current = category;
        while (current != null) {
            breadcrumb.add(0, mapper.toResponseDto(current));
            current = current.getParent();
        }
        return new CategoryWithBreadcrumbDto(mapper.toResponseDto(category), breadcrumb);
    }

    @Override
    public Page<ProductResponseDto> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productService.findProductsInCategoryTree(categoryId, pageable);
    }

    // Helper methods
    private void validateUniqueSlug(Long excludeId, String slug) {
        Long idToExclude = excludeId != null ? excludeId : -1L;
        if (repository.existsBySlugAndIdNot(slug, idToExclude)) {
            throw new IllegalArgumentException("Slug '" + slug + "' is already taken");
        }
    }

    private void validateNoCycle(Category child, Category parent) {
        Category current = parent;
        while (current.getParent().getId() != 0) {
            if (current.getId().equals(child.getId())) {
                throw new IllegalStateException("Cycle detected in category hierarchy");
            }
            current = current.getParent();
        }
    }
}