package com.instrument.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seo_config")
public class SeoConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 页面标识：home, products, product-detail, yishujia, artist-detail, news, news-detail, about, contact 等 */
    @Column(unique = true, nullable = false, length = 50)
    private String pagePath;

    /** 页面显示名称（后台用） */
    @Column(length = 50)
    private String pageName;

    /** SEO 标题模板，支持占位符 {{name}}, {{category}} 等 */
    @Column(length = 200)
    private String titleTemplate;

    /** Meta description */
    @Column(length = 500)
    private String description;

    /** Meta keywords */
    @Column(length = 300)
    private String keywords;

    /** OG 图片 URL */
    @Column(length = 500)
    private String ogImage;

    /** 在 sitemap 中的优先级 0.0~1.0 */
    private Double priority;

    /** sitemap 更新频率：always, hourly, daily, weekly, monthly, yearly, never */
    @Column(length = 10)
    private String changefreq;

    /** 是否包含在 sitemap 中 */
    private Boolean includeInSitemap;

    private LocalDateTime updatedAt;

    public SeoConfig() {}

    public SeoConfig(String pagePath, String pageName, String titleTemplate) {
        this.pagePath = pagePath;
        this.pageName = pageName;
        this.titleTemplate = titleTemplate;
        this.includeInSitemap = true;
        this.priority = 0.8;
        this.changefreq = "weekly";
    }

    @PrePersist
    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPagePath() { return pagePath; }
    public void setPagePath(String pagePath) { this.pagePath = pagePath; }
    public String getPageName() { return pageName; }
    public void setPageName(String pageName) { this.pageName = pageName; }
    public String getTitleTemplate() { return titleTemplate; }
    public void setTitleTemplate(String titleTemplate) { this.titleTemplate = titleTemplate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }
    public String getOgImage() { return ogImage; }
    public void setOgImage(String ogImage) { this.ogImage = ogImage; }
    public Double getPriority() { return priority; }
    public void setPriority(Double priority) { this.priority = priority; }
    public String getChangefreq() { return changefreq; }
    public void setChangefreq(String changefreq) { this.changefreq = changefreq; }
    public Boolean getIncludeInSitemap() { return includeInSitemap; }
    public void setIncludeInSitemap(Boolean includeInSitemap) { this.includeInSitemap = includeInSitemap; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}