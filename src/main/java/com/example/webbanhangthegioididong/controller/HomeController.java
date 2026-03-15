package com.example.webbanhangthegioididong.controller;

import com.example.webbanhangthegioididong.service.CategoryService;
import com.example.webbanhangthegioididong.service.ProductService;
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
    public String home(Model model) {
        // Lấy sản phẩm khuyến mãi
        model.addAttribute("promotionProducts", productService.getPromotionProducts());
        // Lấy sản phẩm thường (không khuyến mãi)
        model.addAttribute("regularProducts", productService.getRegularProducts());
        // Lấy category tree cho navigation
        model.addAttribute("categoryTree", categoryService.buildCategoryTree());
        return "home/home";
    }
}

