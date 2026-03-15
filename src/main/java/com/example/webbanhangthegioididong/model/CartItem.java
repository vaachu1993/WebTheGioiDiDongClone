package com.example.webbanhangthegioididong.model;

public class CartItem {
    private Product product;
    private int quantity;
    // Constructors
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    // Getters and Setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubtotal() {
        if (product.getIsPromotion() != null && product.getIsPromotion()) {
            // Nếu không giới hạn số lượng (null) hoặc số lượng khuyến mãi > 0 và đủ đáp ứng
            // Logic cũ: không có promotionQuantity thì là unlimited
            // Logic mới: promotionQuantity có thể giới hạn

            // Nếu promotionQuantity null, coi như không giới hạn (hoặc xử lý tùy ý, ở đây tôi giả sử null = unlimited)
            if (product.getPromotionQuantity() == null) {
                 return quantity * product.getDiscountedPrice();
            }

            int promoQty = Math.min(quantity, product.getPromotionQuantity());
            int regularQty = Math.max(0, quantity - promoQty);

            // Nếu quantity <= promotionQuantity thì promoQty = quantity, regularQty = 0 -> Giá KM hết
            // Nếu quantity > promotionQuantity thì tách ra
            return (promoQty * product.getDiscountedPrice()) + (regularQty * product.getPrice());
        }
        return quantity * product.getPrice();
    }
}
