package com.instrument.dto;

import java.io.Serializable;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long productId;
    private String name;
    private String imageUrl;
    private String specValue;   // 选中的规格值
    private double price;
    private int quantity;
    private int stock;          // 该SKU库存

    public CartItem() {}

    public CartItem(Long productId, String name, String imageUrl, String specValue,
                    double price, int quantity, int stock) {
        this.productId = productId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.specValue = specValue;
        this.price = price;
        this.quantity = quantity;
        this.stock = stock;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSpecValue() { return specValue; }
    public void setSpecValue(String specValue) { this.specValue = specValue; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getSubtotal() {
        return price * quantity;
    }
}
