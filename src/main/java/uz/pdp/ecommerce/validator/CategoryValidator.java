package uz.pdp.ecommerce.validator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.category.CategoryCreateDto;
import uz.pdp.ecommerce.dto.category.CategoryUpdateDto;
import uz.pdp.ecommerce.exceptions.ValidationException;
import uz.pdp.ecommerce.repository.CategoryRepository;


@Component
@RequiredArgsConstructor
public class CategoryValidator {

    private final CategoryRepository repository;

    public void validateCreate(CategoryCreateDto dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new ValidationException("Category name is required");
        }

        // check if category with same name already exists
        if (repository.findAll().stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(dto.getName()))) {
            throw new ValidationException("Category name already exists");
        }
    }

    public void validateUpdate(Long id, CategoryUpdateDto dto) {
        if (dto.getName() != null && dto.getName().isBlank()) {
            throw new ValidationException("Category name cannot be empty");
        }

        // check for duplicate name if name is being updated
        if (dto.getName() != null) {
            repository.findAll().stream()
                    .filter(c -> !c.getId().equals(id))
                    .filter(c -> c.getName().equalsIgnoreCase(dto.getName()))
                    .findAny()
                    .ifPresent(c -> {
                        throw new ValidationException("Category name already exists");
                    });
        }
    }
}
