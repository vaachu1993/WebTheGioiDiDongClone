package com.example.webbanhangthegioididong.controller;

import com.example.webbanhangthegioididong.model.Order;
import com.example.webbanhangthegioididong.model.User;
import com.example.webbanhangthegioididong.service.CartService;
import com.example.webbanhangthegioididong.service.OrderService;
import com.example.webbanhangthegioididong.service.MomoService;
import com.example.webbanhangthegioididong.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private MomoService momoService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String showCart(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("cartTotal", cartService.getCartTotal());
        model.addAttribute("cartItemCount", cartService.getCartItemCount());
        return "/cart/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                           @RequestParam(defaultValue = "1") int quantity) {
        cartService.addToCart(productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long productId,
                                 @RequestParam int quantity) {
        cartService.updateQuantity(productId, quantity);
        return "redirect:/cart";
    }

    @GetMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId) {
        cartService.removeFromCart(productId);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String showCheckout(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("cartTotal", cartService.getCartTotal());
        model.addAttribute("shippingFee", cartService.getShippingFee());
        model.addAttribute("finalTotal", cartService.getFinalTotal());
        model.addAttribute("projectedPoints", cartService.getProjectedPoints());
        return "/cart/checkout";
    }

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam String customerName,
                                  @RequestParam(required = false) String phone,
                                  @RequestParam(required = false) String address,
                                  @RequestParam(required = false) String note,
                                  @RequestParam String paymentMethod,
                                  @RequestParam(required = false) String voucherCode,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {
        if (cartService.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }

        // Get user if authenticated
        User user = null;
        if (userDetails != null) {
            user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        }

        // Lưu order và order details vào database
        Order order = orderService.createOrder(customerName, phone, address, note, cartService.getCartItems(), paymentMethod, user, voucherCode);

        if ("Momo".equals(paymentMethod)) {
            try {
                // Tạo orderId duy nhất bằng cách kết hợp orderId DB và thời gian hiện tại
                // Ví dụ: 5-1773369892
                // Momo yêu cầu mã đơn hàng là duy nhất
                String uniqueOrderId = order.getId() + "-" + System.currentTimeMillis();

                // Sử dụng thông tin đơn giản cho orderInfo để tránh lỗi encoding ký tự đặc biệt
                String orderInfo = "Thanh toan don hang " + order.getId();

                String payUrl = momoService.createPaymentUrl(uniqueOrderId, order.getTotalAmount().longValue(), orderInfo);
                return "redirect:" + payUrl;
            } catch (Exception e) {
                e.printStackTrace();
                model.addAttribute("error", "Lỗi khi tạo giao dịch Momo: " + e.getMessage());
            }
        }

        model.addAttribute("customerName", customerName);
        model.addAttribute("orderId", order.getId());
        model.addAttribute("paymentMethod", order.getPaymentMethod());
        model.addAttribute("message", "Đặt hàng thành công! Cảm ơn bạn " + customerName);

        // Cart đã được clear trong OrderService.createOrder()

        return "/cart/order-confirmation";
    }

    @GetMapping("/result")
    public String handleMomoResult(@RequestParam(required = false) String resultCode,
                                   @RequestParam(required = false) String orderId,
                                   Model model) {
        String displayOrderId = orderId;
        // Tách lấy mã đơn hàng gốc từ chuỗi uniqueOrderId (ví dụ: 5-1773369892 -> 5)
        if (orderId != null && orderId.contains("-")) {
             displayOrderId = orderId.split("-")[0];
        }

        if ("0".equals(resultCode)) {
             model.addAttribute("message", "Thanh toán Momo thành công cho đơn hàng: " + displayOrderId);
             model.addAttribute("orderId", displayOrderId);
        } else {
             model.addAttribute("message", "Thanh toán Momo thất bại cho đơn hàng: " + displayOrderId);
             // Có thể cần xử lý đơn hàng thất bại ở đây (ví dụ: đánh dấu là chưa thanh toán hoặc bị hủy)
             model.addAttribute("orderId", displayOrderId);
        }
        return "/cart/order-confirmation";
    }
}
