package nguyenhoangminhtri2280603364.controller;

import nguyenhoangminhtri2280603364.model.Category;
import nguyenhoangminhtri2280603364.service.CategoryService;
import nguyenhoangminhtri2280603364.service.FileUploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final FileUploadService fileUploadService;

    // Hiển thị danh sách danh mục
    @GetMapping
    public String listCategories(Model model) {
        // Get categories in hierarchical order (parent followed by children)
        var categories = categoryService.getAllCategoriesHierarchical();
        model.addAttribute("categories", categories);

        // Add children count for each category
        var childrenCountMap = new java.util.HashMap<Long, Long>();
        categories.forEach(cat -> {
            childrenCountMap.put(cat.getId(), categoryService.getChildrenCount(cat.getId()));
        });
        model.addAttribute("childrenCountMap", childrenCountMap);

        return "admin/categories/list";
    }

    // Hiển thị form thêm danh mục mới
    @GetMapping("/new")
    public String showCreateForm(@RequestParam(value = "parentId", required = false) Long parentId,
                                 Model model) {
        Category category = new Category();

        if (parentId != null) {
            category.setParentId(parentId);

            // Get parent category to set level
            categoryService.getCategoryById(parentId).ifPresent(parent -> {
                // Set level = parent level + 1
                category.setLevel(parent.getLevel() != null ? parent.getLevel() + 1 : 2);
            });
        }

        model.addAttribute("category", category);
        model.addAttribute("allCategories", categoryService.getAllCategories());
        model.addAttribute("parentCategories", categoryService.getParentCategories());

        return "admin/categories/form";
    }

    // Xử lý thêm danh mục mới
    @PostMapping
    public String createCategory(@Valid @ModelAttribute("category") Category category,
                                BindingResult result,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("parentCategories", categoryService.getParentCategories());
            return "admin/categories/form";
        }

        try {
            // Xử lý upload hình ảnh
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = fileUploadService.saveCategoryFile(imageFile);
                category.setImageUrl(imageUrl);
            }

            // Auto-generate slug if not provided
            if (category.getSlug() == null || category.getSlug().isEmpty()) {
                category.setSlug(categoryService.generateSlug(category.getName()));
            }

            // Auto-calculate level
            category.setLevel(categoryService.calculateLevel(category.getParentId()));

            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm danh mục thành công!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi tải lên hình ảnh: " + e.getMessage());
            model.addAttribute("parentCategories", categoryService.getParentCategories());
            return "admin/categories/form";
        }

        return "redirect:/categories";
    }

    // Hiển thị form chỉnh sửa danh mục
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return categoryService.getCategoryById(id)
                .map(category -> {
                    model.addAttribute("category", category);
                    model.addAttribute("allCategories", categoryService.getAllCategories());
                    model.addAttribute("parentCategories", categoryService.getParentCategories());
                    return "admin/categories/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy danh mục!");
                    return "redirect:/categories";
                });
    }

    // Xử lý cập nhật danh mục
    @PostMapping("/update/{id}")
    public String updateCategory(@PathVariable Long id,
                                @Valid @ModelAttribute("category") Category category,
                                BindingResult result,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allCategories", categoryService.getAllCategories());
            model.addAttribute("parentCategories", categoryService.getParentCategories());
            return "admin/categories/form";
        }

        try {
            // Get existing category to preserve data
            Category existingCategory = categoryService.getCategoryById(id)
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            // Debug logging
            System.out.println("=== UPDATE CATEGORY DEBUG ===");
            System.out.println("Received icon: " + category.getIcon());
            System.out.println("Received imageUrl: " + category.getImageUrl());
            System.out.println("ImageFile empty: " + (imageFile == null || imageFile.isEmpty()));
            System.out.println("Existing icon: " + existingCategory.getIcon());
            System.out.println("Existing imageUrl: " + existingCategory.getImageUrl());

            // Handle icon vs image priority
            boolean hasNewIcon = category.getIcon() != null && !category.getIcon().trim().isEmpty();
            boolean hasNewImage = imageFile != null && !imageFile.isEmpty();

            if (hasNewIcon) {
                // User selected an icon
                System.out.println("Using new icon: " + category.getIcon());
                category.setImageUrl(null);

                // Delete old image file if exists
                if (existingCategory.getImageUrl() != null && !existingCategory.getImageUrl().isEmpty()) {
                    System.out.println("Deleting old image: " + existingCategory.getImageUrl());
                    fileUploadService.deleteFile(existingCategory.getImageUrl());
                }
            }
            else if (hasNewImage) {
                // User uploaded a new image
                System.out.println("Using new image");
                category.setIcon(null);

                // Delete old image file if exists
                if (existingCategory.getImageUrl() != null && !existingCategory.getImageUrl().isEmpty()) {
                    System.out.println("Deleting old image: " + existingCategory.getImageUrl());
                    fileUploadService.deleteFile(existingCategory.getImageUrl());
                }

                String imageUrl = fileUploadService.saveCategoryFile(imageFile);
                category.setImageUrl(imageUrl);
                System.out.println("New image saved: " + imageUrl);
            }
            else {
                // No new icon or image - keep existing values
                System.out.println("No changes to icon/image, keeping existing");
                category.setIcon(existingCategory.getIcon());
                category.setImageUrl(existingCategory.getImageUrl());
            }

            // Auto-generate slug if not provided
            if (category.getSlug() == null || category.getSlug().isEmpty()) {
                category.setSlug(categoryService.generateSlug(category.getName()));
            }

            // Auto-calculate level
            category.setLevel(categoryService.calculateLevel(category.getParentId()));

            System.out.println("Final icon before save: " + category.getIcon());
            System.out.println("Final imageUrl before save: " + category.getImageUrl());
            System.out.println("=== END DEBUG ===");

            categoryService.updateCategory(id, category);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật danh mục thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi tải lên hình ảnh: " + e.getMessage());
        }

        return "redirect:/categories";
    }

    // Xóa danh mục
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/categories";
    }

    // Xem chi tiết danh mục
    @GetMapping("/{id}")
    public String viewCategory(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return categoryService.getCategoryById(id)
                .map(category -> {
                    model.addAttribute("category", category);
                    return "admin/categories/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy danh mục!");
                    return "redirect:/categories";
                });
    }
}
