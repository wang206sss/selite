package com.instrument.service;

import com.instrument.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Set;

public interface ProductService {
    List<Product> getAllProducts();
    Page<Product> getAllProducts(Pageable pageable);
    Product getProductById(Long id);
    Product saveProduct(Product product);
    void deleteProduct(Long id);
    long getTotalProductCount();
    
    // 特色产品管理
    List<Product> getFeaturedProducts();
    void updateProductFeaturedStatus(Long id, boolean featured);
    
    // 分类管理
    Set<String> getAllCategories();
    void addCategory(String category);
    void deleteCategory(String category);
    void updateCategory(String oldCategory, String newCategory);
    Page<Product> getProductsByCategory(String category, Pageable pageable);
    
    // 搜索功能
    Page<Product> searchProducts(String keyword, Pageable pageable);

    // 价格范围筛选
    Page<Product> getProductsByPriceRange(String priceRange, Pageable pageable);

    // 获取所有不同的适用人群
    List<String> getDistinctTargetAudiences();

    // 获取已发布的产品（前端显示用）
    List<Product> getPublishedProducts();
    Page<Product> getPublishedProducts(Pageable pageable);

    // 校验：同状态下是否存在同名
    boolean existsByNameAndStatus(String name, String status);
    boolean existsByNameAndStatusAndIdNot(String name, String status, Long id);
}