package com.instrument.service.impl;

import com.instrument.entity.Category;
import com.instrument.entity.Product;
import com.instrument.repository.CategoryRepository;
import com.instrument.repository.ProductRepository;
import com.instrument.service.CategoryService;
import com.instrument.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryService categoryService;

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Override
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public long getTotalProductCount() {
        return productRepository.count();
    }

    @Override
    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrue();
    }

    @Override
    public void updateProductFeaturedStatus(Long id, boolean featured) {
        Product product = getProductById(id);
        if (product != null) {
            product.setFeatured(featured);
            productRepository.save(product);
        }
    }

    @Override
    public Set<String> getAllCategories() {
        // 从categories表中获取所有产品分类，而不是从products表中提取
        List<Category> categories = categoryRepository.findByType(Category.CategoryType.PRODUCT_CATEGORY);
        return categories.stream()
                .map(Category::getName)
                .collect(Collectors.toSet());
    }

    @Override
    public void addCategory(String category) {
        // Delegate to CategoryService to persist in the categories table
        if (category != null && !category.trim().isEmpty()) {
            categoryService.addCategory(category.trim(), Category.CategoryType.PRODUCT_CATEGORY);
        }
    }

    @Override
    public void deleteCategory(String category) {
        // Delete from categories table
        categoryService.deleteCategory(category, Category.CategoryType.PRODUCT_CATEGORY);
        // Update all products that use this category
        List<Product> products = productRepository.findByCategory(category);
        for (Product product : products) {
            product.setCategory(null);
            productRepository.save(product);
        }
    }

    @Override
    public void updateCategory(String oldCategory, String newCategory) {
        // Update in categories table
        categoryService.updateCategory(oldCategory, newCategory, Category.CategoryType.PRODUCT_CATEGORY);
        // Update all products that use this category
        List<Product> products = productRepository.findByCategory(oldCategory);
        for (Product product : products) {
            product.setCategory(newCategory);
            productRepository.save(product);
        }
    }

    @Override
    public Page<Product> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategory(category, pageable);
    }

    @Override
    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchProducts(keyword, pageable);
    }

    @Override
    public List<String> getDistinctTargetAudiences() {
        List<String> audiences = productRepository.findDistinctTargetAudiences();
        return audiences != null ? audiences : List.of();
    }

    @Override
    public Page<Product> getProductsByPriceRange(String priceRange, Pageable pageable) {
        double minPrice = 0;
        double maxPrice = Double.MAX_VALUE;
        
        if (priceRange != null && !priceRange.isEmpty()) {
            String[] ranges = priceRange.split("-");
            try {
                minPrice = Double.parseDouble(ranges[0]);
                if (ranges.length > 1) {
                    maxPrice = Double.parseDouble(ranges[1]);
                }
            } catch (NumberFormatException e) {
                // If price range is invalid, use default values
            }
        }
        
        if (maxPrice > minPrice) {
            return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
        } else {
            return productRepository.findByPriceGreaterThanEqual(minPrice, pageable);
        }
    }

    @Override
    public List<Product> getPublishedProducts() {
        return productRepository.findByStatus("published");
    }

    @Override
    public Page<Product> getPublishedProducts(Pageable pageable) {
        return productRepository.findByStatus("published", pageable);
    }

    @Override
    public boolean existsByNameAndStatus(String name, String status) {
        return productRepository.existsByNameAndStatus(name, status);
    }

    @Override
    public boolean existsByNameAndStatusAndIdNot(String name, String status, Long id) {
        return productRepository.existsByNameAndStatusAndIdNot(name, status, id);
    }
}