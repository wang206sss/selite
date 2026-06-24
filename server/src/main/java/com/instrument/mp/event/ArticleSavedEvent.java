package com.instrument.mp.event;

import com.instrument.mp.entity.ArticleLang;
import java.util.List;

/** 文章保存事件 — 携带主表ID和中文翻译数据，供异步翻译监听器消费 */
public class ArticleSavedEvent {
    private final Long articleId;
    private final List<ArticleLang> zhTranslations;

    public ArticleSavedEvent(Long articleId, List<ArticleLang> zhTranslations) {
        this.articleId = articleId;
        this.zhTranslations = zhTranslations;
    }

    public Long getArticleId() { return articleId; }
    public List<ArticleLang> getZhTranslations() { return zhTranslations; }
}
