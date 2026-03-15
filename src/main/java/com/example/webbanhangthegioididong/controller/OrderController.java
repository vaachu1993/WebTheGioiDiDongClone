package com.example.webbanhangthegioididong.controller;

import com.example.webbanhangthegioididong.model.CartItem;
import com.example.webbanhangthegioididong.model.Order;
import com.example.webbanhangthegioididong.model.Product;
import com.example.webbanhangthegioididong.model.User;
import com.example.webbanhangthegioididong.service.CartService;
import com.example.webbanhangthegioididong.service.OrderService;
import com.example.webbanhangthegioididong.service.UserService;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private CartService cartService;
    @Autowired
    private UserService userService;

    @GetMapping("/checkout")
    public String checkout(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
            model.addAttribute("user", user);
        }
        return "/cart/checkout";
    }
    @PostMapping("/submit")
    public String submitOrder(@RequestParam("customerName") String customerName,
                              @RequestParam("phone") String phone,
                              @RequestParam("address") String address,
                              @RequestParam(value = "note", required = false) String note,
                              @RequestParam(value = "paymentMethod", defaultValue = "COD") String paymentMethod,
                              @RequestParam(value = "voucherCode", required = false) String voucherCode,
                              @AuthenticationPrincipal UserDetails userDetails) {
        List<CartItem> cartItems = cartService.getCartItems();
        if (cartItems.isEmpty()) {
            return "redirect:/cart"; // Redirect if cart is empty
        }
        User user = null;
        if (userDetails != null) {
            user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        }
        orderService.createOrder(customerName, phone, address, note, cartItems, paymentMethod, user, voucherCode);
        return "redirect:/order/confirmation";
    }

    @GetMapping("/confirmation")
    public String orderConfirmation(Model model) {
        model.addAttribute("message", "Your order has been successfully placed.");
        return "cart/order-confirmation";
    }
}
