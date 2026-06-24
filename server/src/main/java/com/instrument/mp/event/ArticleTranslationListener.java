package com.instrument.mp.event;

import com.instrument.common.lang.LanguageEnum;
import com.instrument.mp.entity.ArticleLang;
import com.instrument.mp.mapper.ArticleLangMapper;
import com.instrument.service.TranslationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

/**
 * 文章翻译异步监听器
 * 在新增/修改事务提交后触发，将中文内容翻译为 en_US、ja_JP 并写入附表
 * 翻译失败不影响主业务流程
 */
@Component
public class ArticleTranslationListener {
    private static final Logger log = LoggerFactory.getLogger(ArticleTranslationListener.class);
    // 翻译目标语种（不含默认zh_CN） [新增] RU_RU
    private static final List<String> TARGET_LANGS = List.of(
            LanguageEnum.EN_US.getCode(),
            LanguageEnum.JA_JP.getCode(),
            LanguageEnum.RU_RU.getCode()
    );

    private final TranslationService translationService;
    private final ArticleLangMapper langMapper;

    public ArticleTranslationListener(TranslationService translationService,
                                       ArticleLangMapper langMapper) {
        this.translationService = translationService;
        this.langMapper = langMapper;
    }

    /**
     * 事务提交后异步执行 — 不阻塞主流程，失败不影响主数据
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onArticleSaved(ArticleSavedEvent event) {
        Long articleId = event.getArticleId();
        List<ArticleLang> zhList = event.getZhTranslations();
        if (zhList == null || zhList.isEmpty()) return;

        for (ArticleLang zh : zhList) {
            for (String targetLang : TARGET_LANGS) {
                try {
                    // 翻译标题
                    String titleTrans = null;
                    if (zh.getTitle() != null && !zh.getTitle().isEmpty()) {
                        titleTrans = translationService.translate(zh.getTitle(),
                                    LanguageEnum.getDefault().getShortCode(), targetLang);
                    }
                    // 翻译摘要
                    String summaryTrans = null;
                    if (zh.getSummary() != null && !zh.getSummary().isEmpty()) {
                        summaryTrans = translationService.translate(zh.getSummary(),
                                    LanguageEnum.getDefault().getShortCode(), targetLang);
                    }
                    // 翻译正文
                    String contentTrans = null;
                    if (zh.getContent() != null && !zh.getContent().isEmpty()) {
                        contentTrans = translationService.translate(zh.getContent(),
                                    LanguageEnum.getDefault().getShortCode(), targetLang);
                    }

                    // 写入附表 — 不存在则插入
                    ArticleLang existing = langMapper.selectOne(
                            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ArticleLang>()
                                .eq(ArticleLang::getArticleId, articleId)
                                .eq(ArticleLang::getLangCode, targetLang));
                    if (existing != null) {
                        if (titleTrans != null) existing.setTitle(titleTrans);
                        if (summaryTrans != null) existing.setSummary(summaryTrans);
                        if (contentTrans != null) existing.setContent(contentTrans);
                        langMapper.updateById(existing);
                    } else if (titleTrans != null) {
                        ArticleLang lang = new ArticleLang(articleId, targetLang, titleTrans);
                        lang.setSummary(summaryTrans);
                        lang.setContent(contentTrans);
                        langMapper.insert(lang);
                    }
                } catch (Exception e) {
                    log.error("异步翻译失败 articleId={} targetLang={}: {}", articleId, targetLang, e.getMessage());
                    // 失败不抛出，不影响主流程
                }
            }
        }
        log.info("异步翻译完成 articleId={}", articleId);
    }
}
