package nguyenhoangminhtri2280603364.controller;

import nguyenhoangminhtri2280603364.model.Product;
import nguyenhoangminhtri2280603364.service.CategoryService;
import nguyenhoangminhtri2280603364.service.FileUploadService;
import nguyenhoangminhtri2280603364.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;

import java.io.IOException;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final FileUploadService fileUploadService;

    // Hiển thị danh sách sản phẩm
    @GetMapping
    public String listProducts(Model model,
                               @RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "10") int size) {
        Page<Product> productPage = productService.getProductsPaginated(page - 1, size);
        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        return "admin/products/list";
    }

    // Hiển thị form thêm sản phẩm mới
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/products/form";
    }

    // Xử lý thêm sản phẩm mới
    @PostMapping
    public String createProduct(@Valid @ModelAttribute("product") Product product,
                               BindingResult result,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/products/form";
        }

        try {
            // Xử lý upload hình ảnh
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = fileUploadService.saveFile(imageFile);
                product.setImageUrl(imageUrl);
            }

            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm sản phẩm thành công!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi tải lên hình ảnh: " + e.getMessage());
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/products/form";
        }

        return "redirect:/products";
    }

    // Hiển thị form chỉnh sửa sản phẩm
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    model.addAttribute("categories", categoryService.getAllCategories());
                    return "admin/products/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy sản phẩm!");
                    return "redirect:/products";
                });
    }

    // Xử lý cập nhật sản phẩm
    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable Long id,
                               @Valid @ModelAttribute("product") Product product,
                               BindingResult result,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/products/form";
        }

        try {
            // Xử lý upload hình ảnh mới
            if (imageFile != null && !imageFile.isEmpty()) {
                // Lấy sản phẩm cũ để xóa hình ảnh cũ
                productService.getProductById(id).ifPresent(oldProduct -> {
                    if (oldProduct.getImageUrl() != null) {
                        fileUploadService.deleteFile(oldProduct.getImageUrl());
                    }
                });

                String imageUrl = fileUploadService.saveFile(imageFile);
                product.setImageUrl(imageUrl);
            }

            productService.updateProduct(id, product);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật sản phẩm thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi tải lên hình ảnh: " + e.getMessage());
        }

        return "redirect:/products";
    }

    // Xóa sản phẩm
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Xóa hình ảnh trước khi xóa sản phẩm
            productService.getProductById(id).ifPresent(product -> {
                if (product.getImageUrl() != null) {
                    fileUploadService.deleteFile(product.getImageUrl());
                }
            });

            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/products";
    }

    // Xem chi tiết sản phẩm
    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    return "admin/products/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy sản phẩm!");
                    return "redirect:/products";
                });
    }

    // API lấy danh sách sản phẩm khuyến mãi
    @GetMapping("/api/promotion-products")
    @ResponseBody
    public java.util.List<Product> getPromotionProducts() {
        return productService.getPromotionProducts();
    }
}
