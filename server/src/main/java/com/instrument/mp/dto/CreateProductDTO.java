package com.instrument.mp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/** 新增商品请求体 — 主表字段 + 多语种翻译列表 */
public class CreateProductDTO {

    // ===== 主表非文本字段 =====
    @NotBlank(message = "分类不能为空")
    private String category;

    @NotBlank(message = "品牌不能为空")
    private String brand;

    @NotBlank(message = "型号不能为空")
    private String model;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    private Double originalPrice;

    @Min(value = 0, message = "库存不能为负数")
    private Integer stockQuantity = 0;

    private Boolean inStock = true;
    private String imageUrl;
    private String mainImages;
    private String targetAudience;
    private Boolean featured = false;
    private Integer sortOrder = 0;
    private String status = "published";

    // ===== 多语言翻译 =====
    @NotNull(message = "至少需要一个语种的翻译")
    @Size(min = 1, message = "至少需要一个语种的翻译")
    @Valid
    private List<LangItem> translations;

    /** 单个语种翻译 */
    public static class LangItem {
        @NotBlank(message = "语言代码不能为空")
        private String langCode;    // zh_CN / en / ja ...

        @NotBlank(message = "商品名称不能为空")
        @Size(max = 500)
        private String name;

        @Size(max = 500)
        private String subtitle;

        @Size(max = 2000)
        private String brief;

        private String detail;      // 富文本HTML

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

    // ===== Getters/Setters 主表字段 =====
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
