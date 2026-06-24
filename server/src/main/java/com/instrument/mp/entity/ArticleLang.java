package com.instrument.mp.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/** 文章多语言附表 — 映射 article_i18n */
@TableName("article_i18n")
public class ArticleLang {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long articleId;
    private String langCode;        // zh_CN / en / ja ...
    private String title;           // 标题
    private String summary;         // 摘要
    private String content;         // 正文HTML

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public ArticleLang() {}
    public ArticleLang(Long articleId, String langCode, String title) {
        this.articleId = articleId; this.langCode = langCode; this.title = title;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public String getLangCode() { return langCode; }
    public void setLangCode(String langCode) { this.langCode = langCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
