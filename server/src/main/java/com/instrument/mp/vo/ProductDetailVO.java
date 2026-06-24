package com.instrument.mp.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 商品详情VO — 含完整详情HTML + 规格JSON */
public class ProductDetailVO {
    private Long id;
    private String name;
    private String subtitle;
    private String brief;
    private String detail;          // 富文本HTML
    private String category;
    private String brand;
    private String model;
    private BigDecimal price;
    private Double originalPrice;
    private String imageUrl;
    private String mainImages;
    private String targetAudience;
    private Boolean inStock;
    private Integer stockQuantity;
    private Boolean featured;
    private Double rating;
    private Integer reviewCount;
    private Integer sortOrder;
    private String status;
    private String specTypesData;    // JSON
    private String specValuesData;
    private String priceInventoryData;
    private String gifts;
    private String langCode;        // 实际返回的语种
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public String getBrief() { return brief; }
    public void setBrief(String brief) { this.brief = brief; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(Double originalPrice) { this.originalPrice = originalPrice; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getMainImages() { return mainImages; }
    public void setMainImages(String mainImages) { this.mainImages = mainImages; }
    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }
    public Boolean getInStock() { return inStock; }
    public void setInStock(Boolean inStock) { this.inStock = inStock; }
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSpecTypesData() { return specTypesData; }
    public void setSpecTypesData(String specTypesData) { this.specTypesData = specTypesData; }
    public String getSpecValuesData() { return specValuesData; }
    public void setSpecValuesData(String specValuesData) { this.specValuesData = specValuesData; }
    public String getPriceInventoryData() { return priceInventoryData; }
    public void setPriceInventoryData(String priceInventoryData) { this.priceInventoryData = priceInventoryData; }
    public String getGifts() { return gifts; }
    public void setGifts(String gifts) { this.gifts = gifts; }
    public String getLangCode() { return langCode; }
    public void setLangCode(String langCode) { this.langCode = langCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
