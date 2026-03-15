package com.example.webbanhangthegioididong.service;


import com.example.webbanhangthegioididong.model.CartItem;
import com.example.webbanhangthegioididong.model.Product;
import com.example.webbanhangthegioididong.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.List;

@Service
@SessionScope
public class CartService {
    private List<CartItem> cartItems = new ArrayList<>();

    @Autowired
    private ProductRepository productRepository;

    public void addToCart(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        // Check if product already in cart
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        // Add new item
        cartItems.add(new CartItem(product, quantity));
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public int getCartItemCount() {
        return cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public double getCartTotal() {
        return cartItems.stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }

    public double getShippingFee() {
        double subtotal = getCartTotal();
        int itemCount = getCartItemCount();
        if (subtotal >= 1000000 && itemCount >= 2) {
            return 0;
        }
        return 30000;
    }

    public double getFinalTotal() {
        return getCartTotal() + getShippingFee();
    }

    public int getProjectedPoints() {
        return (int) (getCartTotal() / 15000) * 2;
    }

    public void removeFromCart(Long productId) {
        cartItems.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    public void updateQuantity(Long productId, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(productId)) {
                if (quantity > 0) {
                    item.setQuantity(quantity);
                } else {
                    removeFromCart(productId);
                }
                return;
            }
        }
    }

    public void clearCart() {
        cartItems.clear();
    }
}
