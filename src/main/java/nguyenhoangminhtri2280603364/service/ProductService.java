package nguyenhoangminhtri2280603364.service;

import nguyenhoangminhtri2280603364.model.Product;
import nguyenhoangminhtri2280603364.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Page<Product> getProductsPaginated(int page, int size) {
        return productRepository.findAll(PageRequest.of(page, size));
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        product.setName(productDetails.getName());
        product.setPrice(productDetails.getPrice());
        product.setDescription(productDetails.getDescription());
        product.setCategory(productDetails.getCategory());

        // Cập nhật thông tin khuyến mãi
        product.setIsPromotion(productDetails.getIsPromotion());
        product.setPromotionPercent(productDetails.getPromotionPercent());
        product.setPromotionQuantity(productDetails.getPromotionQuantity());

        // Chỉ cập nhật imageUrl nếu có giá trị mới
        if (productDetails.getImageUrl() != null && !productDetails.getImageUrl().isEmpty()) {
            product.setImageUrl(productDetails.getImageUrl());
        }

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sản phẩm với ID: " + id);
        }
        productRepository.deleteById(id);
    }

    // Lấy danh sách sản phẩm khuyến mãi
    public List<Product> getPromotionProducts() {
        return productRepository.findByIsPromotionTrueOrderByPromotionPercentDesc();
    }

    // Lấy danh sách sản phẩm thường (không khuyến mãi)
    public List<Product> getRegularProducts() {
        return productRepository.findByIsPromotionFalseOrIsPromotionIsNullOrderByIdDesc();
    }
}

