package com.instrument.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryType type;

    @Size(max = 200, message = "分类描述长度不能超过200个字符")
    private String description;

    /** 机器标识码（用于i18n key映射: category.{code}），自动从name生成 */
    @Size(max = 50)
    @Column(length = 50)
    private String code;

    public enum CategoryType {
        PRODUCT_CATEGORY, TONE, BRAND, NEWS_CATEGORY, ARTIST_GENRE, TARGET_AUDIENCE
    }

    // 构造函数
    public Category() {}

    public Category(String name, CategoryType type) {
        this.name = name;
        this.type = type;
    }

    public Category(String name, CategoryType type, String code) {
        this.name = name;
        this.type = type;
        this.code = code;
    }

    // getter和setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CategoryType getType() { return type; }
    public void setType(CategoryType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    @PrePersist
    @PreUpdate
    private void autoCode() {
        if (this.code == null || this.code.isBlank()) {
            if (this.name != null && !this.name.isBlank()) {
                // 中文转拼音首字母或直接用name的简化形式
                this.code = this.name.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_").toLowerCase();
            }
        }
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", type=" + type +
                '}';
    }
}