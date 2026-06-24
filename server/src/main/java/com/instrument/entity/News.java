package com.instrument.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "news")
public class News {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "新闻标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "新闻内容不能为空")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Size(max = 500, message = "摘要长度不能超过500个字符")
    private String summary;

    @Size(max = 100, message = "作者名称长度不能超过100个字符")
    private String author;

    @Size(max = 50, message = "分类长度不能超过50个字符")
    private String category; // 产品发布、企业动态、行业资讯等

    @Size(max = 255, message = "图片URL长度不能超过255个字符")
    private String imageUrl;

    @Size(max = 255, message = "标签长度不能超过255个字符")
    private String tags; // 逗号分隔的标签

    @Column(nullable = false)
    private LocalDateTime publishDate;

    private LocalDateTime updateDate;

    @Column(nullable = false)
    private boolean published = false; // 是否发布

    private int viewCount = 0; // 浏览次数

    private int commentCount = 0; // 评论次数

    @Column(nullable = false)
    private boolean featured = false; // 是否推荐

    @Size(max = 255, message = "SEO描述长度不能超过255个字符")
    private String seoDescription;

    @Size(max = 100, message = "SEO关键词长度不能超过100个字符")
    private String seoKeywords;

    // 构造函数
    public News() {
        this.publishDate = LocalDateTime.now();
        this.updateDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public LocalDateTime getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public int getViewCount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public int getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public void setSeoDescription(String seoDescription) {
        this.seoDescription = seoDescription;
    }

    public String getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    @PreUpdate
    public void preUpdate() {
        this.updateDate = LocalDateTime.now();
    }
} 