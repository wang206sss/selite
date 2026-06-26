package com.instrument.repository;

import com.instrument.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // 按分类查询产品
    @Query("SELECT p FROM Product p WHERE p.category = :category")
    Page<Product> findByCategory(@Param("category") String category, Pageable pageable);
    
    // 按分类查询产品（返回List）
    @Query("SELECT p FROM Product p WHERE p.category = :category")
    List<Product> findByCategory(@Param("category") String category);
    
    // 按关键词搜索产品
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR p.description LIKE CONCAT('%', :keyword, '%') OR LOWER(p.model) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchProducts(@Param("keyword") String keyword, Pageable pageable);
    
    // 按价格范围查询产品
    @Query("SELECT p FROM Product p WHERE p.price >= :minPrice AND p.price < :maxPrice")
    Page<Product> findByPriceBetween(@Param("minPrice") double minPrice, @Param("maxPrice") double maxPrice, Pageable pageable);

    // 按最低价格查询产品
    @Query("SELECT p FROM Product p WHERE p.price >= :minPrice")
    Page<Product> findByPriceGreaterThanEqual(@Param("minPrice") double minPrice, Pageable pageable);
    
    // 获取特色产品
    @Query("SELECT p FROM Product p WHERE p.featured = true")
    List<Product> findByFeaturedTrue();
    
    @Query("SELECT p FROM Product p WHERE p.featured = true")
    Page<Product> findFeaturedProducts(Pageable pageable);
    
    // 根据状态查询产品
    List<Product> findByStatus(String status);
    Page<Product> findByStatus(String status, Pageable pageable);

    // 按名称与状态查重（发布/草稿）
    boolean existsByNameAndStatus(String name, String status);
    boolean existsByNameAndStatusAndIdNot(String name, String status, Long id);
    
    // 按名称查找任意状态（用于业务校验）
    List<Product> findByName(String name);
    
    // 获取所有不同的分类
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL AND p.category != ''")
    List<String> findDistinctCategories();

    // 获取所有不同的适用人群
    @Query("SELECT DISTINCT p.targetAudience FROM Product p WHERE p.targetAudience IS NOT NULL AND p.targetAudience != ''")
    List<String> findDistinctTargetAudiences();
}