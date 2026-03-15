package com.example.webbanhangthegioididong.controller;

import com.example.webbanhangthegioididong.repository.CategoryRepository;
import com.example.webbanhangthegioididong.repository.OrderRepository;
import com.example.webbanhangthegioididong.repository.ProductRepository;
import com.example.webbanhangthegioididong.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @GetMapping
    public String redirectToDashboard() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalCategories", categoryRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("recentOrders", orderRepository.findTop5ByOrderByOrderDateDesc());
        return "admin/dashboard";
    }
}
