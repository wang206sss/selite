package com.instrument.vo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ProductDetailVO {
    private Long id;
    private String name;
    private String category;
    private Double price;
    private String description;
    private String manufacturer;
    private String model;
    private String origin;
    private String unit;
    private Integer minOrderQuantity;
    private String warranty;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean featured;
    private double rating;
    
    // 转换后的字段
    private List<String> images;
    private List<SpecType> specTypes;
    private List<SpecValue> specValues;
    private List<PriceInventory> priceInventory;
    private String displayPrice;
    
    // 内部类定义规格类型
    public static class SpecType {
        private Long id;
        private String name;
        private Integer level;
        private Long parentId;
        private List<Long> children;
        private List<Long> values;
        
        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Integer getLevel() { return level; }
        public void setLevel(Integer level) { this.level = level; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public List<Long> getChildren() { return children; }
        public void setChildren(List<Long> children) { this.children = children; }
        public List<Long> getValues() { return values; }
        public void setValues(List<Long> values) { this.values = values; }
    }
    
    // 内部类定义规格值
    public static class SpecValue {
        private Long id;
        private Long typeId;
        private String value;
        
        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getTypeId() { return typeId; }
        public void setTypeId(Long typeId) { this.typeId = typeId; }
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }
    
    // 内部类定义价格库存
    public static class PriceInventory {
        private Long id;
        private Map<Long, Long> specValueIds;
        private Double price;
        private Integer stock;
        private Integer availableStock;
        private Integer reservedStock;
        
        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Map<Long, Long> getSpecValueIds() { return specValueIds; }
        public void setSpecValueIds(Map<Long, Long> specValueIds) { this.specValueIds = specValueIds; }
        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
        public Integer getStock() { return stock; }
        public void setStock(Integer stock) { this.stock = stock; }
        public Integer getAvailableStock() { return availableStock; }
        public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }
        public Integer getReservedStock() { return reservedStock; }
        public void setReservedStock(Integer reservedStock) { this.reservedStock = reservedStock; }
    }
    
    // getters and setters for all fields
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Integer getMinOrderQuantity() { return minOrderQuantity; }
    public void setMinOrderQuantity(Integer minOrderQuantity) { this.minOrderQuantity = minOrderQuantity; }
    public String getWarranty() { return warranty; }
    public void setWarranty(String warranty) { this.warranty = warranty; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public List<SpecType> getSpecTypes() { return specTypes; }
    public void setSpecTypes(List<SpecType> specTypes) { this.specTypes = specTypes; }
    public List<SpecValue> getSpecValues() { return specValues; }
    public void setSpecValues(List<SpecValue> specValues) { this.specValues = specValues; }
    public List<PriceInventory> getPriceInventory() { return priceInventory; }
    public void setPriceInventory(List<PriceInventory> priceInventory) { this.priceInventory = priceInventory; }
    public String getDisplayPrice() { return displayPrice; }
    public void setDisplayPrice(String displayPrice) { this.displayPrice = displayPrice; }
}