package com.example.webbanhangthegioididong.service;

import com.example.webbanhangthegioididong.model.CartItem;
import com.example.webbanhangthegioididong.model.Order;
import com.example.webbanhangthegioididong.model.OrderDetail;
import com.example.webbanhangthegioididong.model.Product;
import com.example.webbanhangthegioididong.model.User;
import com.example.webbanhangthegioididong.model.Voucher;
import com.example.webbanhangthegioididong.model.UserVoucher;
import com.example.webbanhangthegioididong.repository.OrderDetailRepository;
import com.example.webbanhangthegioididong.repository.OrderRepository;
import com.example.webbanhangthegioididong.repository.ProductRepository;
import com.example.webbanhangthegioididong.repository.UserVoucherRepository;
import com.example.webbanhangthegioididong.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderDetailRepository orderDetailRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CartService cartService;  // Assuming you have a CartService
    @Autowired
    private UserService userService;
    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private UserVoucherRepository userVoucherRepository;

    @Transactional
    public Order createOrder(String customerName, String phone, String address, String note, List<CartItem> cartItems, String paymentMethod, User user, String voucherCode) {
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setPhone(phone);
        order.setAddress(address);
        order.setNote(note);
        order.setPaymentMethod(paymentMethod);
        if (user != null) {
            order.setUser(user);
            if (customerName == null || customerName.isEmpty()) order.setCustomerName(user.getUsername());
            if (phone == null || phone.isEmpty()) order.setPhone(user.getPhone());
        }

        // Initialize total amount
        double finalTotalAmount = 0;

        // Save order first to get ID (needed for Details), but we update total later
        order.setTotalAmount(0.0);
        order = orderRepository.save(order);

        for (CartItem item : cartItems) {
            Product dbProduct = productRepository.findById(item.getProduct().getId())
                                .orElse(item.getProduct());

            // Split logic based on DB product (fresh data)
            int quantity = item.getQuantity();
            int promoQty = 0;
            int regularQty = quantity;

            if (dbProduct.getIsPromotion() != null && dbProduct.getIsPromotion()) {
                if (dbProduct.getPromotionQuantity() == null) {
                     promoQty = quantity;
                     regularQty = 0;
                } else {
                     promoQty = Math.min(quantity, dbProduct.getPromotionQuantity());
                     regularQty = Math.max(0, quantity - promoQty);

                     // Update stock
                     if (promoQty > 0) {
                         dbProduct.setPromotionQuantity(dbProduct.getPromotionQuantity() - promoQty);
                         productRepository.save(dbProduct);
                     }
                }
            } else {
                 regularQty = quantity;
            }

            // Calculate item total using fresh prices/quantities
            double itemTotal = (promoQty * dbProduct.getDiscountedPrice()) + (regularQty * dbProduct.getPrice());
            finalTotalAmount += itemTotal;

            // Create details
            if (promoQty > 0) {
                OrderDetail detail = new OrderDetail();
                detail.setOrder(order);
                detail.setProduct(dbProduct);
                detail.setQuantity(promoQty);
                detail.setPrice(dbProduct.getDiscountedPrice());
                orderDetailRepository.save(detail);
            }
            if (regularQty > 0) {
                OrderDetail detail = new OrderDetail();
                detail.setOrder(order);
                detail.setProduct(dbProduct);
                detail.setQuantity(regularQty);
                detail.setPrice(dbProduct.getPrice());
                orderDetailRepository.save(detail);
            }
        }

        // Finalize Order Total
        double shippingFee = 30000;
        // Logic shipping fee check based on NEW total
        int itemCount = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        if (finalTotalAmount >= 1000000 && itemCount >= 2) {
            shippingFee = 0;
        }

        // Apply Voucher
        double discount = 0.0;
        if (user != null && voucherCode != null && !voucherCode.isEmpty()) {
            Voucher voucher = voucherRepository.findByCode(voucherCode); // Need to add findByCode to Repo
            if (voucher != null) {
                // Check if user owns it and it's unused (Assuming UserVoucher tracks usage)
                List<UserVoucher> uvList = userVoucherRepository.findByUserAndIsUsedFalse(user);
                // Filter specifically for this voucher code
                UserVoucher validUserVoucher = uvList.stream()
                        .filter(uv -> uv.getVoucher().getCode().equals(voucherCode))
                        .findFirst()
                        .orElse(null);

                if (validUserVoucher != null) {
                    discount = voucher.getDiscountAmount();
                    validUserVoucher.setUsed(true);
                    userVoucherRepository.save(validUserVoucher);
                    order.setVoucherCode(voucherCode);
                    order.setDiscountAmount(discount);
                }
            }
        }

        double grandTotal = Math.max(0, finalTotalAmount + shippingFee - discount);
        order.setTotalAmount(grandTotal);

        // Get points from CartService as requested
        int points = cartService.getProjectedPoints();
        order.setPoints(points);

        // Update User loyalty points
        if (user != null) {
            int currentPoints = user.getLoyaltyPoints() == null ? 0 : user.getLoyaltyPoints();
            user.setLoyaltyPoints(currentPoints + points);
            userService.save(user);
        }

        orderRepository.save(order);


        // Clear the cart after order placement
        cartService.clearCart();

        return order;
    }
}
