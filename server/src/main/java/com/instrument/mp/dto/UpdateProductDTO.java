package com.instrument.mp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/** 修改商品 — 所有字段可选，传入即更新，不传保持原值 */
public class UpdateProductDTO {

    // ===== 主表字段(可选) =====
    private String category;
    private String brand;
    private String model;
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    private Double originalPrice;
    @Min(value = 0, message = "库存不能为负数")
    private Integer stockQuantity;
    private Boolean inStock;
    private String imageUrl;
    private String mainImages;
    private String targetAudience;
    private Boolean featured;
    private Integer sortOrder;
    private String status;

    // ===== 指定语种翻译(可选) — 传入则更新该语种，不影响其他语种 =====
    @Valid
    private List<LangItem> translations;

    public static class LangItem {
        @NotBlank(message = "语言代码不能为空")
        private String langCode;
        @Size(max = 500)
        private String name;
        @Size(max = 500)
        private String subtitle;
        @Size(max = 2000)
        private String brief;
        private String detail;

        public String getLangCode() { return langCode; }
        public void setLangCode(String langCode) { this.langCode = langCode; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSubtitle() { return subtitle; }
        public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
        public String getBrief() { return brief; }
        public void setBrief(String brief) { this.brief = brief; }
        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }
    }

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
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    public Boolean getInStock() { return inStock; }
    public void setInStock(Boolean inStock) { this.inStock = inStock; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getMainImages() { return mainImages; }
    public void setMainImages(String mainImages) { this.mainImages = mainImages; }
    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<LangItem> getTranslations() { return translations; }
    public void setTranslations(List<LangItem> translations) { this.translations = translations; }
}
