package com.example.webbanhangthegioididong.repository;

import com.example.webbanhangthegioididong.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Tìm tất cả sản phẩm khuyến mãi, sắp xếp theo % giảm giá giảm dần
    List<Product> findByIsPromotionTrueOrderByPromotionPercentDesc();

    // Tìm tất cả sản phẩm KHÔNG khuyến mãi, sắp xếp theo ID giảm dần (mới nhất)
    List<Product> findByIsPromotionFalseOrIsPromotionIsNullOrderByIdDesc();
}
