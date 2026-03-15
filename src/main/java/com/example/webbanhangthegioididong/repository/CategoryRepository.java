package com.example.webbanhangthegioididong.repository;

import com.example.webbanhangthegioididong.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Find all parent categories (parentId = null) ordered by sortOrder
    List<Category> findByParentIdIsNullOrderBySortOrderAsc();

    // Find all child categories of a specific parent ordered by sortOrder
    List<Category> findByParentIdOrderBySortOrderAsc(Long parentId);

    // Find all child categories (parentId != null)
    List<Category> findByParentIdIsNotNull();

    // Check if a category has children
    boolean existsByParentId(Long parentId);

    // Count children of a category
    long countByParentId(Long parentId);

    // Find by parent ID (without ordering) - for backward compatibility
    List<Category> findByParentId(Long parentId);

    // Find by parent ID null (without ordering) - for backward compatibility
    List<Category> findByParentIdIsNull();
}
