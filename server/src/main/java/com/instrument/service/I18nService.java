package com.instrument.service;

import com.instrument.entity.ArticleI18n;
import com.instrument.entity.ProductI18n;
import com.instrument.repository.ArticleI18nRepository;
import com.instrument.repository.ProductI18nRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 多语言解析服务 — 纯数据库实现，无Redis依赖
 *
 * 降级策略: 目标语言 → 默认语言(zh) → 任意一条 → null
 */
@Service
public class I18nService {
    private static final Logger log = LoggerFactory.getLogger(I18nService.class);
    public static final String DEFAULT_LANG = "zh";

    @Autowired
    private ProductI18nRepository productI18nRepo;

    @Autowired
    private ArticleI18nRepository articleI18nRepo;

    @Autowired(required = false)
    private TranslationService translationService;

    @Autowired(required = false)
    private LocaleResolver localeResolver;

    /** 获取当前请求的语言代码 */
    public String currentLang() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null && localeResolver != null) {
                HttpServletRequest request = attrs.getRequest();
                Locale locale = localeResolver.resolveLocale(request);
                String lang = locale.getLanguage();
                log.info("[i18n] currentLang() = {} (full locale: {})", lang, locale);
                return lang;
            }
        } catch (Exception ignored) {
            log.warn("[i18n] currentLang() failed, returning default", ignored);
        }
        log.info("[i18n] currentLang() = {} (default, localeResolver={})", DEFAULT_LANG, localeResolver != null);
        return DEFAULT_LANG;
    }

    // ========== Product ==========

    /**
     * 批量填充产品多语言文本字段
     * @param products  产品列表（会被原地修改）
     * @param langCode  目标语言
     */
    public void fillProducts(List<com.instrument.entity.Product> products, String langCode) {
        if (products == null || products.isEmpty()) return;
        log.info("[i18n] fillProducts called: {} products, langCode={}, translationService={}",
                products.size(), langCode, translationService != null ? "available" : "NULL");
        if (DEFAULT_LANG.equals(langCode)) {
            log.info("[i18n] fillProducts skipped: lang is default (zh)");
            return; // 中文无需查附表
        }

        List<Long> ids = products.stream().map(com.instrument.entity.Product::getId).collect(Collectors.toList());
        List<ProductI18n> i18nList = productI18nRepo.findByProductIdInAndLangCodeIn(ids, List.of(langCode, DEFAULT_LANG));
        log.info("[i18n] product_i18n table query: {} results for {} product ids", i18nList.size(), ids.size());

        // 按 productId 分组
        Map<Long, List<ProductI18n>> grouped = i18nList.stream()
                .collect(Collectors.groupingBy(ProductI18n::getProductId));

        for (com.instrument.entity.Product p : products) {
            List<ProductI18n> candidates = grouped.get(p.getId());
            if (candidates == null || candidates.isEmpty()) {
                // 数据库无翻译 → 调用 TranslationService 实时翻译（自动缓存）
                log.info("[i18n] Product[{}] '{}' - no DB translation, falling back to API", p.getId(), p.getName());
                translateProductFields(p, langCode);
                continue;
            }

            // 降级: 优先目标语言 → zh → 第一条
            ProductI18n best = candidates.stream()
                    .filter(i -> langCode.equals(i.getLangCode())).findFirst()
                    .orElse(candidates.stream().filter(i -> DEFAULT_LANG.equals(i.getLangCode())).findFirst()
                    .orElse(candidates.get(0)));

            if (best.getName() != null) p.setName(best.getName());
            if (best.getBrief() != null) p.setBriefDescription(best.getBrief());
            if (best.getDetail() != null) p.setDescription(best.getDetail());
        }
    }

    /** 填充单个产品的多语言文本 */
    public void fillProduct(com.instrument.entity.Product product, String langCode) {
        if (product == null || DEFAULT_LANG.equals(langCode)) return;
        fillProducts(List.of(product), langCode);
    }

    /**
     * 实时翻译产品字段（数据库无翻译时的兜底方案）
     * 同时翻译 name、briefDescription 以及所有规格属性值
     */
    private void translateProductFields(com.instrument.entity.Product p, String langCode) {
        if (translationService == null) {
            log.warn("[i18n] translateProductFields skipped: translationService is NULL!");
            return;
        }
        try {
            p.setName(translateText(p.getName(), langCode));
            p.setBriefDescription(translateText(p.getBriefDescription(), langCode));
            p.setMaterial(translateText(p.getMaterial(), langCode));
            p.setFinish(translateText(p.getFinish(), langCode));
            p.setKey(translateText(p.getKey(), langCode));
            p.setBrand(translateText(p.getBrand(), langCode));
            p.setModel(translateText(p.getModel(), langCode));
            p.setTargetAudience(translateText(p.getTargetAudience(), langCode));
            p.setColor(translateText(p.getColor(), langCode));
            p.setSpringType(translateText(p.getSpringType(), langCode));
            p.setCategory(translateText(p.getCategory(), langCode));
        } catch (Exception e) {
            log.warn("[i18n] Real-time translation fallback failed for product {}: {}", p.getId(), e.getMessage());
        }
    }

    /** 翻译单个文本字段，null/空 返回原文，自动处理HTML */
    public String translateText(String text, String langCode) {
        if (text == null || text.isEmpty() || translationService == null) return text;
        // HTML内容走HTML翻译（保留结构），纯文本走普通翻译
        if (text.contains("<") && text.contains(">")) {
            String translated = translationService.t(text);
            return (translated != null && !translated.isEmpty()) ? translated : text;
        }
        String translated = translationService.translate(text, DEFAULT_LANG, langCode);
        return (translated != null && !translated.isEmpty()) ? translated : text;
    }

    /** 保存产品翻译 */
    public void saveProductI18n(Long productId, String langCode,
                                 String name, String subtitle, String brief, String detail) {
        ProductI18n i18n = productI18nRepo.findByProductIdAndLangCode(productId, langCode)
                .orElse(new ProductI18n(productId, langCode, name));
        i18n.setName(name);
        if (subtitle != null) i18n.setSubtitle(subtitle);
        if (brief != null) i18n.setBrief(brief);
        if (detail != null) i18n.setDetail(detail);
        productI18nRepo.save(i18n);
    }

    // ========== Artist ==========

    /** 批量填充艺术家多语言文本 */
    public void fillArtists(List<com.instrument.entity.Artist> artists, String langCode) {
        if (artists == null || artists.isEmpty()) return;
        if (DEFAULT_LANG.equals(langCode)) return;
        for (com.instrument.entity.Artist a : artists) {
            translateArtistFields(a, langCode);
        }
    }

    /** 填充单个艺术家 */
    public void fillArtist(com.instrument.entity.Artist artist, String langCode) {
        if (artist == null || DEFAULT_LANG.equals(langCode)) return;
        translateArtistFields(artist, langCode);
    }

    private void translateArtistFields(com.instrument.entity.Artist a, String langCode) {
        if (translationService == null) return;
        try {
            a.setName(translateText(a.getName(), langCode));
            a.setStageName(translateText(a.getStageName(), langCode));
            a.setGenre(translateText(a.getGenre(), langCode));
            a.setNationality(translateText(a.getNationality(), langCode));
            a.setBiography(translateText(a.getBiography(), langCode));
            a.setAchievements(translateText(a.getAchievements(), langCode));
            a.setRepresentativeWorks(translateText(a.getRepresentativeWorks(), langCode));
            a.setTags(translateText(a.getTags(), langCode));
            a.setActiveYears(translateText(a.getActiveYears(), langCode));
        } catch (Exception e) {
            log.warn("[i18n] Artist translation fallback failed for {}: {}", a.getId(), e.getMessage());
        }
    }

    // ========== Article (News) ==========

    /**
     * 批量填充文章多语言文本
     */
    public void fillArticles(List<com.instrument.entity.News> articles, String langCode) {
        if (articles == null || articles.isEmpty()) return;
        if (DEFAULT_LANG.equals(langCode)) return;

        List<Long> ids = articles.stream().map(com.instrument.entity.News::getId).collect(Collectors.toList());
        List<ArticleI18n> i18nList = articleI18nRepo.findByArticleIdInAndLangCodeIn(ids, List.of(langCode, DEFAULT_LANG));

        Map<Long, List<ArticleI18n>> grouped = i18nList.stream()
                .collect(Collectors.groupingBy(ArticleI18n::getArticleId));

        for (com.instrument.entity.News a : articles) {
            List<ArticleI18n> candidates = grouped.get(a.getId());
            if (candidates == null || candidates.isEmpty()) {
                // 数据库无翻译 → 调用 TranslationService 实时翻译（自动缓存到 article_i18n）
                translateArticleFields(a, langCode);
                continue;
            }

            ArticleI18n best = candidates.stream()
                    .filter(i -> langCode.equals(i.getLangCode())).findFirst()
                    .orElse(candidates.stream().filter(i -> DEFAULT_LANG.equals(i.getLangCode())).findFirst()
                    .orElse(candidates.get(0)));

            if (best.getTitle() != null) a.setTitle(best.getTitle());
            if (best.getSummary() != null) a.setSummary(best.getSummary());
            if (best.getContent() != null) a.setContent(best.getContent());
        }
    }

    /** 实时翻译文章字段（数据库无翻译时的兜底） */
    private void translateArticleFields(com.instrument.entity.News a, String langCode) {
        if (translationService == null) return;
        try {
            if (a.getTitle() != null) a.setTitle(translateText(a.getTitle(), langCode));
            if (a.getSummary() != null) a.setSummary(translateText(a.getSummary(), langCode));
            if (a.getContent() != null) a.setContent(translateText(a.getContent(), langCode));
            if (a.getAuthor() != null) a.setAuthor(translateText(a.getAuthor(), langCode));
            if (a.getCategory() != null) a.setCategory(translateText(a.getCategory(), langCode));
        } catch (Exception e) {
            log.warn("[i18n] Article translation fallback failed for {}: {}", a.getId(), e.getMessage());
        }
    }

    /** 填充单篇文章 */
    public void fillArticle(com.instrument.entity.News article, String langCode) {
        if (article == null || DEFAULT_LANG.equals(langCode)) return;
        fillArticles(List.of(article), langCode);
    }

    /** 保存文章翻译 */
    public void saveArticleI18n(Long articleId, String langCode, String title, String summary, String content) {
        ArticleI18n i18n = articleI18nRepo.findByArticleIdAndLangCode(articleId, langCode)
                .orElse(new ArticleI18n(articleId, langCode, title));
        i18n.setTitle(title);
        if (summary != null) i18n.setSummary(summary);
        if (content != null) i18n.setContent(content);
        articleI18nRepo.save(i18n);
    }
}
