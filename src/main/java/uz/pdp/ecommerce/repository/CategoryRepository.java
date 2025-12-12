package uz.pdp.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.ecommerce.dto.category.CategoryResponseDto;
import uz.pdp.ecommerce.entity.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsBySlugAndIdNot(String slug, Long id);
    List<Category> findAllByParentId(Long parentId);
    List<Category> findAllByParentIsNull();
}
