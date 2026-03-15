package com.example.webbanhangthegioididong.service;

import com.example.webbanhangthegioididong.dto.CategoryTree;
import com.example.webbanhangthegioididong.model.Category;
import com.example.webbanhangthegioididong.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;

    // Get all categories (both parent and child)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get only parent categories (parentId = null)
    public List<Category> getParentCategories() {
        return categoryRepository.findByParentIdIsNull();
    }

    // Get child categories of a specific parent
    public List<Category> getChildCategories(Long parentId) {
        return categoryRepository.findByParentId(parentId);
    }

    // Get all child categories (regardless of parent)
    public List<Category> getAllChildCategories() {
        return categoryRepository.findByParentIdIsNotNull();
    }

    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // Save category (works for both parent and child)
    public Category saveCategory(Category category) {
        // Validate parent exists if parentId is provided
        if (category.getParentId() != null) {
            categoryRepository.findById(category.getParentId())
                    .orElseThrow(() -> new RuntimeException("Danh mục cha không tồn tại với ID: " + category.getParentId()));
        }
        return categoryRepository.save(category);
    }

    public Category updateCategory(Long id, Category categoryDetails) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));

        // Update name
        category.setName(categoryDetails.getName());

        // Update slug
        if (categoryDetails.getSlug() != null && !categoryDetails.getSlug().isEmpty()) {
            category.setSlug(categoryDetails.getSlug());
        }

        // Update parentId (allow changing parent or making it a parent category)
        if (categoryDetails.getParentId() != null) {
            // Validate parent exists
            categoryRepository.findById(categoryDetails.getParentId())
                    .orElseThrow(() -> new RuntimeException("Danh mục cha không tồn tại với ID: " + categoryDetails.getParentId()));

            // Prevent setting self as parent
            if (categoryDetails.getParentId().equals(id)) {
                throw new RuntimeException("Danh mục không thể là cha của chính nó");
            }
        }
        category.setParentId(categoryDetails.getParentId());

        // Update icon (can be null to clear)
        category.setIcon(categoryDetails.getIcon());

        // Update imageUrl (can be null to clear)
        category.setImageUrl(categoryDetails.getImageUrl());


        // Update sortOrder
        if (categoryDetails.getSortOrder() != null) {
            category.setSortOrder(categoryDetails.getSortOrder());
        }

        // Update level
        if (categoryDetails.getLevel() != null) {
            category.setLevel(categoryDetails.getLevel());
        }

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy danh mục với ID: " + id);
        }

        // Check if category has children
        if (categoryRepository.existsByParentId(id)) {
            throw new RuntimeException("Không thể xóa danh mục có danh mục con. Vui lòng xóa các danh mục con trước.");
        }

        categoryRepository.deleteById(id);
    }

    // Check if category has children
    public boolean hasChildren(Long categoryId) {
        return categoryRepository.existsByParentId(categoryId);
    }

    // Get children count
    public long getChildrenCount(Long categoryId) {
        return categoryRepository.countByParentId(categoryId);
    }

    // Auto-generate slug from name
    public String generateSlug(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        return name.toLowerCase()
                .replaceAll("đ", "d")
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }

    // Calculate level based on parent
    public int calculateLevel(Long parentId) {
        if (parentId == null) {
            return 1;
        }
        Optional<Category> parent = getCategoryById(parentId);
        if (parent.isPresent() && parent.get().getLevel() != null) {
            return parent.get().getLevel() + 1;
        }
        return 2;
    }

    /**
     * Build hierarchical category tree for homepage navigation
     * Returns 3-level structure:
     * Level 1 (parentId = null) - Main navbar categories
     * Level 2 (parentId = level1.id) - Category groups in dropdown
     * Level 3 (parentId = level2.id) - Subcategories items in dropdown
     */
    public List<CategoryTree> buildCategoryTree() {
        List<CategoryTree> tree = new ArrayList<>();

        // Get Level 1 categories (parentId = null) - sorted by sortOrder
        List<Category> level1Categories = categoryRepository.findByParentIdIsNullOrderBySortOrderAsc();

        for (Category level1 : level1Categories) {
            CategoryTree level1Node = new CategoryTree(level1);

            // Get Level 2 categories (children of level1) - sorted by sortOrder
            List<Category> level2Categories = categoryRepository.findByParentIdOrderBySortOrderAsc(level1.getId());

            for (Category level2 : level2Categories) {
                CategoryTree level2Node = new CategoryTree(level2);

                // Get Level 3 categories (children of level2) - sorted by sortOrder
                List<Category> level3Categories = categoryRepository.findByParentIdOrderBySortOrderAsc(level2.getId());

                for (Category level3 : level3Categories) {
                    CategoryTree level3Node = new CategoryTree(level3);
                    level2Node.addChild(level3Node);
                }

                level1Node.addChild(level2Node);
            }

            tree.add(level1Node);
        }

        return tree;
    }

    /**
     * Get root categories ordered by sortOrder (for navbar display)
     */
    public List<Category> getRootCategories() {
        return categoryRepository.findByParentIdIsNullOrderBySortOrderAsc();
    }

    /**
     * Get children of a specific category ordered by sortOrder
     */
    public List<Category> getChildCategoriesOrdered(Long parentId) {
        return categoryRepository.findByParentIdOrderBySortOrderAsc(parentId);
    }

    /**
     * Get all categories in hierarchical order
     * Parents followed immediately by their children
     * Sorted by sortOrder at each level
     */
    public List<Category> getAllCategoriesHierarchical() {
        List<Category> result = new ArrayList<>();

        // Get all parent categories (Level 1) sorted by sortOrder
        List<Category> parents = categoryRepository.findByParentIdIsNullOrderBySortOrderAsc();

        for (Category parent : parents) {
            // Add parent
            result.add(parent);

            // Get children of this parent sorted by sortOrder
            List<Category> children = categoryRepository.findByParentIdOrderBySortOrderAsc(parent.getId());

            // For each child, add it followed immediately by its grandchildren
            for (Category child : children) {
                // Add child (Level 2)
                result.add(child);

                // Add grandchildren of this child (Level 3) immediately after
                List<Category> grandChildren = categoryRepository.findByParentIdOrderBySortOrderAsc(child.getId());
                result.addAll(grandChildren);
            }
        }

        return result;
    }
}

