package nguyenhoangminhtri2280603364.controller;

import nguyenhoangminhtri2280603364.service.CategoryService;
import nguyenhoangminhtri2280603364.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(Model model, jakarta.servlet.http.HttpServletRequest request) {
        // Eagerly instantiate CSRF token to prevent IllegalStateException on large Thymeleaf templates
        org.springframework.security.web.csrf.CsrfToken csrfToken = (org.springframework.security.web.csrf.CsrfToken) request.getAttribute(org.springframework.security.web.csrf.CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        
        // Lấy sản phẩm khuyến mãi
        model.addAttribute("promotionProducts", productService.getPromotionProducts());
        // Lấy sản phẩm thường (không khuyến mãi)
        model.addAttribute("regularProducts", productService.getRegularProducts());
        // Lấy category tree cho navigation
        model.addAttribute("categoryTree", categoryService.buildCategoryTree());
        return "home/home";
    }
}

