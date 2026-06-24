package com.instrument.mp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public class CreateArticleDTO {

    // 主表非文本字段
    private String author;
    private String category;
    private String imageUrl;
    private String tags;
    private LocalDate publishDate = LocalDate.now();
    private Boolean published = true;
    private Boolean featured = false;
    private Integer sortOrder = 0;
    private String seoDescription;
    private String seoKeywords;

    // 多语言翻译
    @NotNull @Size(min = 1) @Valid
    private List<LangItem> translations;

    public static class LangItem {
        @NotBlank private String langCode;
        @NotBlank @Size(max = 500) private String title;
        @Size(max = 2000) private String summary;
        private String content;

        public String getLangCode() { return langCode; }
        public void setLangCode(String langCode) { this.langCode = langCode; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public LocalDate getPublishDate() { return publishDate; }
    public void setPublishDate(LocalDate publishDate) { this.publishDate = publishDate; }
    public Boolean getPublished() { return published; }
    public void setPublished(Boolean published) { this.published = published; }
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public String getSeoDescription() { return seoDescription; }
    public void setSeoDescription(String seoDescription) { this.seoDescription = seoDescription; }
    public String getSeoKeywords() { return seoKeywords; }
    public void setSeoKeywords(String seoKeywords) { this.seoKeywords = seoKeywords; }
    public List<LangItem> getTranslations() { return translations; }
    public void setTranslations(List<LangItem> translations) { this.translations = translations; }
}
