package com.instrument.mp.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/** 商品多语言附表 — 映射 product_i18n 表 */
@TableName("product_i18n")
public class ProductLang {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;         // 商品ID
    private String langCode;        // zh_CN / en / ja ...
    private String name;            // 商品名称
    private String subtitle;        // 副标题
    private String brief;           // 简介
    private String detail;          // 详情HTML

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public ProductLang() {}
    public ProductLang(Long productId, String langCode, String name) {
        this.productId = productId; this.langCode = langCode; this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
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
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
