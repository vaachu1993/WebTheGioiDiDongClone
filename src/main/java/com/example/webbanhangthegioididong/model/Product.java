package com.example.webbanhangthegioididong.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @NotNull(message = "Giá sản phẩm không được để trống")
    @Min(value = 0, message = "Giá sản phẩm phải lớn hơn hoặc bằng 0")
    private Double price;

    private String description;

    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @NotNull(message = "Danh mục không được để trống")
    private Category category;

    // Đánh dấu sản phẩm có khuyến mãi hay không
    private Boolean isPromotion = false;

    // Phần trăm khuyến mãi (0-100)
    @Min(value = 0, message = "Phần trăm khuyến mãi phải từ 0 đến 100")
    @Max(value = 100, message = "Phần trăm khuyến mãi phải từ 0 đến 100")
    private Integer promotionPercent = 0;

    // Số lượng sản phẩm khuyến mãi
    @Min(value = 0, message = "Số lượng sản phẩm khuyến mãi phải lớn hơn hoặc bằng 0")
    private Integer promotionQuantity = 0;

    // Method tính giá sau khuyến mãi
    public Double getDiscountedPrice() {
        if (isPromotion != null && isPromotion && promotionPercent != null && promotionPercent > 0) {
            return price * (100 - promotionPercent) / 100.0;
        }
        return price;
    }

    // Method tính số tiền được giảm
    public Double getDiscountAmount() {
        if (isPromotion != null && isPromotion && promotionPercent != null && promotionPercent > 0) {
            return price * promotionPercent / 100.0;
        }
        return 0.0;
    }
}
