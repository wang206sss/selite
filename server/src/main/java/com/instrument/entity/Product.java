package com.instrument.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 默认构造函数
    public Product() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    private String name;

    @Positive(message = "Price must be positive")
    @Column(nullable = false)
    private double price;
    
    private double originalPrice; // 划线价

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String description;

    // 短描述（单行、不超过30字）
    @Column(name = "brief_description", length = 60)
    private String briefDescription;

    @NotBlank(message = "Category is required")
    @Column(nullable = false)
    private String category;

    // 新增字段
    @NotBlank(message = "Model is required")
    @Column(nullable = false)
    private String model; // 型号
    @Column(name = "saxophone_key")
    private String key; // 调性 (降E调、降B调等)
    private String material; // 材质
    private String finish; // 表面处理(工艺)
    private String color; // 颜色
    private String springType; // 针簧类型
    private String warranty; // 保修期限
    private String targetAudience; // 适用人群
    private String imageUrl; // 产品图片
    private String specifications; // 规格参数
    private boolean inStock; // 库存状态
    private int stockQuantity; // 库存数量
    @NotBlank(message = "Brand is required")
    @Column(nullable = false)
    private String brand; // 品牌
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
    private boolean featured; // 是否推荐
    private double rating; // 评分
    private int reviewCount; // 评论数量
    private String tags; // 产品标签，逗号分隔
    @Lob
    @Column(name = "spec_types_data", columnDefinition = "LONGTEXT")
    private String specTypesData; // 规格类型数据(JSON格式)
    @Lob
    @Column(name = "spec_values_data", columnDefinition = "LONGTEXT")
    private String specValuesData; // 规格值数据(JSON格式)
    @Lob
    @Column(name = "price_inventory_data", columnDefinition = "LONGTEXT")
    private String priceInventoryData; // 价格库存数据(JSON格式)
    
    @Lob
    @Column(name = "main_images", columnDefinition = "LONGTEXT")
    private String mainImages; // 主图，逗号分隔的URL

    @Lob
    @Column(name = "gifts", columnDefinition = "LONGTEXT")
    private String gifts; // 赠品JSON: [{"name":"赠品名","image":"图片URL"},...]

    @Column(nullable = false)
    private String status = "published"; // 产品状态：draft(草稿), published(已发布)

    // 原有Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBriefDescription() { return briefDescription; }
    public void setBriefDescription(String briefDescription) { this.briefDescription = briefDescription; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    // 新增字段的Getters and Setters
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getFinish() { return finish; }
    public void setFinish(String finish) { this.finish = finish; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSpringType() { return springType; }
    public void setSpringType(String springType) { this.springType = springType; }

    public String getWarranty() { return warranty; }
    public void setWarranty(String warranty) { this.warranty = warranty; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSpecifications() { return specifications; }
    public void setSpecifications(String specifications) { this.specifications = specifications; }

    public boolean isInStock() { return inStock; }
    public void setInStock(boolean inStock) { this.inStock = inStock; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    // 规格数据字段的Getters and Setters
    public String getSpecTypesData() { return specTypesData; }
    public void setSpecTypesData(String specTypesData) { this.specTypesData = specTypesData; }

    public String getSpecValuesData() { return specValuesData; }
    public void setSpecValuesData(String specValuesData) { this.specValuesData = specValuesData; }

    public String getPriceInventoryData() { return priceInventoryData; }
    public void setPriceInventoryData(String priceInventoryData) { this.priceInventoryData = priceInventoryData; }

    public String getMainImages() { return mainImages; }
    public void setMainImages(String mainImages) { this.mainImages = mainImages; }

    public String getGifts() { return gifts; }
    public void setGifts(String gifts) { this.gifts = gifts; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // 获取第一张可用图片URL（优先非base64，base64也可用作缩略图）
    public String getFirstImage() {
        // 先尝试从mainImages解析
        if (mainImages != null && !mainImages.trim().isEmpty()) {
            String trimmed = mainImages.trim();
            String base64Fallback = null;
            try {
                if (trimmed.startsWith("[")) {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    java.util.List<String> list = mapper.readValue(trimmed, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<String>>(){});
                    for (String url : list) {
                        if (url != null && !url.trim().isEmpty()) {
                            if (!url.startsWith("data:")) return url.trim();
                            if (base64Fallback == null) base64Fallback = url.trim();
                        }
                    }
                } else {
                    for (String url : trimmed.split(",")) {
                        String t = url.trim();
                        if (!t.isEmpty()) {
                            if (!t.startsWith("data:")) return t;
                            if (base64Fallback == null) base64Fallback = t;
                        }
                    }
                }
            } catch (Exception ignored) {}
            if (base64Fallback != null) return base64Fallback;
        }
        // 回退到imageUrl
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            return imageUrl.trim();
        }
        return "";
    }

    public String getDisplayPrice() {
        if (priceInventoryData == null || priceInventoryData.isEmpty() || priceInventoryData.equals("[]")) {
            return String.format("¥%.2f", price);
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.List<java.util.Map<String, Object>> priceList = mapper.readValue(priceInventoryData, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>(){});
            double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
            for (java.util.Map<String, Object> item : priceList) {
                if (item.get("price") != null) {
                    double p = Double.parseDouble(item.get("price").toString());
                    min = Math.min(min, p);
                    max = Math.max(max, p);
                }
            }
            if (min == Double.MAX_VALUE || max == Double.MIN_VALUE) {
                return String.format("¥%.2f", price);
            }
            if (min == max) {
                return String.format("¥%.2f", min);
            } else {
                return String.format("¥%.2f - ¥%.2f", min, max);
            }
        } catch (Exception e) {
            return String.format("¥%.2f", price);
        }
    }
}