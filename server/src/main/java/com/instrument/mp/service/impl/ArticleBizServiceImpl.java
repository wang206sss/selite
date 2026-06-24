package com.instrument.mp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.common.lang.LanguageEnum;
import com.instrument.mp.config.LanguageContext;
import com.instrument.mp.dto.ArticlePageQuery;
import com.instrument.mp.dto.CreateArticleDTO;
import com.instrument.mp.dto.UpdateArticleDTO;
import com.instrument.mp.entity.Article;
import com.instrument.mp.entity.ArticleLang;
import com.instrument.mp.event.ArticleSavedEvent;
import com.instrument.mp.mapper.ArticleLangMapper;
import com.instrument.mp.mapper.ArticleMapper;
import com.instrument.mp.service.ArticleBizService;
import com.instrument.mp.vo.ArticleAllLangsVO;
import com.instrument.mp.vo.ArticleDetailVO;
import com.instrument.mp.vo.ArticleListVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.ArrayList;

@Service
public class ArticleBizServiceImpl implements ArticleBizService {

    private static final Logger log = LoggerFactory.getLogger(ArticleBizServiceImpl.class);
    private static final String DEFAULT_LANG = LanguageEnum.ZH_CN.getCode();

    private final ArticleMapper articleMapper;
    private final ArticleLangMapper langMapper;
    private final ApplicationEventPublisher eventPublisher;

    public ArticleBizServiceImpl(ArticleMapper articleMapper, ArticleLangMapper langMapper,
                                  ApplicationEventPublisher eventPublisher) {
        this.articleMapper = articleMapper;
        this.langMapper = langMapper;
        this.eventPublisher = eventPublisher;
    }

    // ===== 1. 新增（含重复语种去重） =====
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateArticleDTO dto) {
        // 1.1 主表入库
        Article article = new Article();
        BeanUtils.copyProperties(dto, article);
        articleMapper.insert(article);

        // 1.2 翻译列表按 langCode 去重（重复时保留最后一条，记录日志）
        List<ArticleLang> zhTranslations = new ArrayList<>(); // 收集中文翻译供事件使用
        if (dto.getTranslations() != null && !dto.getTranslations().isEmpty()) {
            Map<String, CreateArticleDTO.LangItem> deduped = new LinkedHashMap<>();
            for (CreateArticleDTO.LangItem t : dto.getTranslations()) {
                String code = LanguageContext.normalize(t.getLangCode());
                if (deduped.containsKey(code)) {
                    log.warn("文章新增: langCode={} 重复, 覆盖前一条", code);
                }
                deduped.put(code, t);
            }
            // 1.3 批量写入去重后的翻译
            for (var entry : deduped.entrySet()) {
                CreateArticleDTO.LangItem t = entry.getValue();
                ArticleLang lang = new ArticleLang(article.getId(), entry.getKey(), t.getTitle());
                lang.setSummary(t.getSummary());
                lang.setContent(t.getContent());
                langMapper.insert(lang);
                // 记录中文翻译
                if (LanguageEnum.ZH_CN.getCode().equals(entry.getKey())) {
                    zhTranslations.add(lang);
                }
            }
        }

        // 1.4 发布事件 → 事务提交后异步翻译为 en_US / ja_JP
        if (!zhTranslations.isEmpty()) {
            eventPublisher.publishEvent(new ArticleSavedEvent(article.getId(), zhTranslations));
        }

        return article.getId();
    }

    // ===== 2. 修改（Upsert 语种翻译 — 存在更新，不存在插入） =====
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UpdateArticleDTO dto) {
        Article article = articleMapper.selectById(id);
        if (article == null) throw new RuntimeException("文章不存在: " + id);

        // 2.1 更新主表（仅更新非 null 字段）
        if (dto.getAuthor() != null) article.setAuthor(dto.getAuthor());
        if (dto.getCategory() != null) article.setCategory(dto.getCategory());
        if (dto.getImageUrl() != null) article.setImageUrl(dto.getImageUrl());
        if (dto.getTags() != null) article.setTags(dto.getTags());
        if (dto.getPublishDate() != null) article.setPublishDate(dto.getPublishDate());
        if (dto.getPublished() != null) article.setPublished(dto.getPublished());
        if (dto.getFeatured() != null) article.setFeatured(dto.getFeatured());
        if (dto.getSortOrder() != null) article.setSortOrder(dto.getSortOrder());
        if (dto.getSeoDescription() != null) article.setSeoDescription(dto.getSeoDescription());
        if (dto.getSeoKeywords() != null) article.setSeoKeywords(dto.getSeoKeywords());
        articleMapper.updateById(article);

        // 2.2 Upsert 翻译: 存在则更新，不存在则插入，不影响其他语种
        if (dto.getTranslations() != null) {
            for (UpdateArticleDTO.LangItem t : dto.getTranslations()) {
                String code = LanguageContext.normalize(t.getLangCode()); // 归一化
                ArticleLang existing = langMapper.selectOne(new LambdaQueryWrapper<ArticleLang>()
                    .eq(ArticleLang::getArticleId, id)
                    .eq(ArticleLang::getLangCode, code));

                if (existing != null) {
                    // 更新已有翻译
                    if (t.getTitle() != null) existing.setTitle(t.getTitle());
                    if (t.getSummary() != null) existing.setSummary(t.getSummary());
                    if (t.getContent() != null) existing.setContent(t.getContent());
                    langMapper.updateById(existing);
                } else {
                    // 不存在 → 插入新语种翻译（Upsert 语义）
                    ArticleLang lang = new ArticleLang(id, code,
                            t.getTitle() != null ? t.getTitle() : "");
                    lang.setSummary(t.getSummary());
                    lang.setContent(t.getContent());
                    langMapper.insert(lang);
                }
            }

            // 若有中文翻译更新 → 发布事件触发异步翻译
            List<ArticleLang> zhUpdated = dto.getTranslations().stream()
                    .filter(t -> LanguageEnum.ZH_CN.getCode().equals(LanguageContext.normalize(t.getLangCode())))
                    .map(t -> {
                        ArticleLang l = new ArticleLang(id, LanguageEnum.ZH_CN.getCode(),
                                t.getTitle() != null ? t.getTitle() : "");
                        l.setSummary(t.getSummary());
                        l.setContent(t.getContent());
                        return l;
                    }).collect(Collectors.toList());
            if (!zhUpdated.isEmpty()) {
                eventPublisher.publishEvent(new ArticleSavedEvent(id, zhUpdated));
            }
        }
    }

    // ===== 3. 删除（事务级联 — 主表+附表同成功同回滚） =====
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        articleMapper.deleteById(id);           // 先删主表
        langMapper.deleteByArticleId(id);       // 再删附表，同一事务回滚
    }

    // ===== 4. 分页列表（先分页查主表，再批量填充翻译） =====
    @Override
    public Page<ArticleListVO> page(ArticlePageQuery query) {
        String lang = LanguageContext.getNormalized();    // 归一化
        String fallback = DEFAULT_LANG;

        // 4.1 先对 news 主表分页（保证条数准确）
        Page<Article> page = new Page<>(query.getPage(), query.getSize());
        IPage<Article> result = articleMapper.selectPageWithLang(page, query);

        List<Article> articles = result.getRecords();
        if (articles.isEmpty()) {
            Page<ArticleListVO> empty = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
            empty.setRecords(List.of());
            return empty;
        }

        // 4.2 收集主表 ID → 批量查附表翻译
        List<Long> ids = articles.stream().map(Article::getId).collect(Collectors.toList());
        List<ArticleLang> langs = langMapper.selectByArticleIdsAndLangs(ids, List.of(lang, fallback));

        // 4.3 按 articleId 分组
        Map<Long, List<ArticleLang>> langMap = langs.stream()
                .collect(Collectors.groupingBy(ArticleLang::getArticleId));

        // 4.4 组装 VO — 降级: 当前语种 → zh_CN → 第一条 → 空字符串
        List<ArticleListVO> vos = articles.stream().map(a -> {
            ArticleListVO vo = new ArticleListVO();
            BeanUtils.copyProperties(a, vo);

            List<ArticleLang> candidates = langMap.getOrDefault(a.getId(), List.of());
            ArticleLang best = candidates.stream()
                    .filter(l -> lang.equals(l.getLangCode())).findFirst()
                    .orElse(candidates.stream().filter(l -> fallback.equals(l.getLangCode())).findFirst()
                    .orElse(candidates.isEmpty() ? null : candidates.get(0)));

            // 空值兜底: title/summary 不会返回 null
            vo.setTitle(best != null && best.getTitle() != null ? best.getTitle() : "");
            vo.setSummary(best != null && best.getSummary() != null ? best.getSummary() : "");
            return vo;
        }).collect(Collectors.toList());

        Page<ArticleListVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(vos);
        return voPage;
    }

    // ===== 5. 单条详情（降级 + 空值兜底） =====
    @Override
    public ArticleDetailVO detail(Long id) {
        String lang = LanguageContext.getNormalized();    // 归一化
        String fallback = DEFAULT_LANG;

        Article article = articleMapper.selectById(id);
        if (article == null) return null;

        List<ArticleLang> langs = langMapper.selectByArticleIdsAndLangs(
                List.of(id), List.of(lang, fallback));

        // 降级: 当前语种 → zh_CN → 第一条
        ArticleLang best = langs.stream()
                .filter(l -> lang.equals(l.getLangCode())).findFirst()
                .orElse(langs.stream().filter(l -> fallback.equals(l.getLangCode())).findFirst()
                .orElse(langs.isEmpty() ? null : langs.get(0)));

        ArticleDetailVO vo = new ArticleDetailVO();
        BeanUtils.copyProperties(article, vo);

        // 空值兜底: COALESCE(当前语种, zh_CN, '') — 所有文本字段不返回 null
        vo.setTitle(best != null && best.getTitle() != null ? best.getTitle() : "");
        vo.setSummary(best != null && best.getSummary() != null ? best.getSummary() : "");
        vo.setContent(best != null && best.getContent() != null ? best.getContent() : "");
        vo.setLangCode(best != null ? best.getLangCode() : lang);
        return vo;
    }

    // ===== 6. 管理端全语种详情 — 返回主表 + 所有语种翻译 =====
    @Override
    public ArticleAllLangsVO allLangs(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) return null;

        // 查所有语种翻译
        List<ArticleLang> allLangs = langMapper.selectList(
                new LambdaQueryWrapper<ArticleLang>()
                        .eq(ArticleLang::getArticleId, id));

        ArticleAllLangsVO vo = new ArticleAllLangsVO();
        BeanUtils.copyProperties(article, vo);

        vo.setTranslations(allLangs.stream().map(l -> {
            ArticleAllLangsVO.LangEntry entry = new ArticleAllLangsVO.LangEntry();
            entry.setLangCode(l.getLangCode());
            entry.setTitle(l.getTitle());
            entry.setSummary(l.getSummary());
            entry.setContent(l.getContent());
            return entry;
        }).collect(Collectors.toList()));

        return vo;
    }
}
