package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.entity.News;
import com.instrument.service.CategoryService;
import com.instrument.service.I18nService;
import com.instrument.service.NewsService;
import com.instrument.service.SeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class NewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private I18nService i18nService;

    @Autowired
    private SeoService seoService;

    private void setSeo(Model model, String pagePath, Map<String, String> vars) {
        var cfg = seoService.findByPagePath(pagePath).orElse(null);
        if (cfg != null) {
            model.addAttribute("seoTitle", seoService.resolveAndTranslate(cfg.getTitleTemplate(), vars));
            model.addAttribute("seoDescription", seoService.resolveAndTranslate(cfg.getDescription() != null ? cfg.getDescription() : "", vars));
            model.addAttribute("seoKeywords", seoService.resolveAndTranslate(cfg.getKeywords() != null ? cfg.getKeywords() : "", vars));
            model.addAttribute("seoOgImage", "");
        }
    }

    // 前台新闻列表页面
    @GetMapping("/news")
    public String newsList(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "8") int size,
                          @RequestParam(required = false) String category,
                          @RequestParam(required = false) String keyword,
                          Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<News> newsPage;

        // code→name 映射：从 categories 表获取新闻分类的 code 和 name
        java.util.Map<String, String> codeToName = new java.util.LinkedHashMap<>();
        java.util.Map<String, String> nameToCode = new java.util.LinkedHashMap<>();
        java.util.List<String> categoryNames = new java.util.ArrayList<>();
        try {
            for (Category c : categoryService.getCategoryEntitiesByType(Category.CategoryType.NEWS_CATEGORY)) {
                String code = c.getCode() != null && !c.getCode().isBlank() ? c.getCode() : c.getName();
                codeToName.put(code, c.getName());
                nameToCode.put(c.getName(), code);
                categoryNames.add(c.getName());
            }
        } catch (Exception e) { /* fallback */ }

        // 如果 category 参数传的是 code，映射到中文名用于查询
        String resolvedCategory = category;
        if (category != null && !category.trim().isEmpty() && codeToName.containsKey(category)) {
            resolvedCategory = codeToName.get(category);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            newsPage = newsService.searchPublishedNews(keyword, pageable);
        } else if (resolvedCategory != null && !resolvedCategory.trim().isEmpty()) {
            newsPage = newsService.getPublishedNewsByCategory(resolvedCategory, pageable);
        } else {
            newsPage = newsService.getPublishedNews(pageable);
        }

        List<News> newsList = newsPage.getContent();
        i18nService.fillArticles(newsList, i18nService.currentLang());
        model.addAttribute("newsList", newsList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", newsPage.getTotalPages());
        model.addAttribute("totalElements", newsPage.getTotalElements());
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);
        // 分类名翻译映射（中文时跳过，避免浪费API配额）
        String lang = i18nService.currentLang();
        java.util.Map<String, String> categoryI18n = new java.util.LinkedHashMap<>();
        for (String cat : categoryNames) {
            categoryI18n.put(cat, "zh".equals(lang) ? cat : i18nService.translateText(cat, lang));
        }
        model.addAttribute("categoryI18n", categoryI18n);
        model.addAttribute("categories", categoryNames);
        model.addAttribute("nameToCode", nameToCode);
        List<News> popularNews = newsService.getPopularNews(5);
        i18nService.fillArticles(popularNews, lang);
        model.addAttribute("popularNews", popularNews);

        // 每个分类的文章数量
        java.util.Map<String, Long> categoryCounts = new java.util.LinkedHashMap<>();
        for (String cat : categoryNames) {
            categoryCounts.put(cat, newsService.getPublishedNewsCountByCategory(cat));
        }
        model.addAttribute("categoryCounts", categoryCounts);

        // SEO
        setSeo(model, "news", Map.of("category", resolvedCategory != null ? resolvedCategory : ""));
        return "news";
    }

    // 前台新闻详情页面
    @GetMapping("/news/{id}")
    public String newsDetail(@PathVariable Long id, Model model) {
        Optional<News> newsOpt = newsService.findPublishedById(id);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            // 增加浏览次数
            newsService.incrementViewCount(id);
            // 保存原始分类名（fillArticle会修改news.category为翻译值，英文名查DB查不到）
            String rawCategory = news.getCategory();
            String lang = i18nService.currentLang();
            i18nService.fillArticle(news, lang);
            model.addAttribute("news", news);
            // 分类描述：用原始中文名查DB，再翻译描述
            if (rawCategory != null) {
                String desc = categoryService.getCategoryDescription(rawCategory, Category.CategoryType.NEWS_CATEGORY);
                if (desc != null && !desc.isEmpty() && !"zh".equals(lang)) {
                    try { desc = i18nService.translateText(desc, lang); } catch (Exception e) {}
                }
                model.addAttribute("categoryDescription", desc);
            }
            // 同分类推荐新闻
            if (news.getCategory() != null) {
                Pageable relatedPageable = PageRequest.of(0, 3);
                Page<News> relatedPage = newsService.getPublishedNewsByCategory(news.getCategory(), relatedPageable);
                List<News> relatedNews = relatedPage.getContent().stream()
                        .filter(n -> !n.getId().equals(id))
                        .collect(java.util.stream.Collectors.toList());
                i18nService.fillArticles(relatedNews, i18nService.currentLang());
                model.addAttribute("relatedNews", relatedNews);
            }
            // SEO
            Map<String, String> vars = new HashMap<>();
            vars.put("title", news.getTitle() != null ? news.getTitle() : "");
            vars.put("summary", news.getSummary() != null ? news.getSummary() : "");
            vars.put("author", news.getAuthor() != null ? news.getAuthor() : "");
            vars.put("category", news.getCategory() != null ? news.getCategory() : "");
            setSeo(model, "news-detail", vars);
            model.addAttribute("seoOgImage", news.getImageUrl() != null ? news.getImageUrl() : "");
            return "news-detail";
        }
        return "redirect:/news";
    }

    // 后台新闻管理列表页面
    @GetMapping("/rollins-waimao/news")
    public String adminNewsList(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) Boolean published,
                               Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<News> newsPage;
        
        if (published != null) {
            newsPage = newsService.getNewsByPublishedStatus(published, pageable);
        } else {
            newsPage = newsService.getAllNews(pageable);
        }
        
        model.addAttribute("newsList", newsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", newsPage.getTotalPages());
        model.addAttribute("totalElements", newsPage.getTotalElements());
        model.addAttribute("published", published);
        model.addAttribute("categories", newsService.getAllCategories());
        model.addAttribute("activePage", "news");
        
        return "admin/news";
    }

    // 后台新闻编辑页面
    @GetMapping("/rollins-waimao/news/new")
    public String newNewsForm(Model model) {
        model.addAttribute("news", new News());
        model.addAttribute("categories", newsService.getAllCategories());
        model.addAttribute("activePage", "news");
        return "admin/news-form";
    }

    // 后台新闻编辑页面
    @GetMapping("/rollins-waimao/news/{id}/edit")
    public String editNewsForm(@PathVariable Long id, Model model) {
        Optional<News> newsOpt = newsService.findById(id);
        if (newsOpt.isPresent()) {
            model.addAttribute("news", newsOpt.get());
            model.addAttribute("categories", newsService.getAllCategories());
            model.addAttribute("activePage", "news");
            return "admin/news-form";
        }
        return "redirect:/rollins-waimao/news-management";
    }

    // 保存新闻
    @PostMapping("/rollins-waimao/news")
    public String saveNews(@ModelAttribute News news) {
        newsService.saveNews(news);
        return "redirect:/rollins-waimao/news-management";
    }

    // 发布新闻
    @PostMapping("/rollins-waimao/news/{id}/publish")
    @ResponseBody
    public String publishNews(@PathVariable Long id) {
        try {
            newsService.publishNews(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // 取消发布新闻
    @PostMapping("/rollins-waimao/news/{id}/unpublish")
    @ResponseBody
    public String unpublishNews(@PathVariable Long id) {
        try {
            newsService.unpublishNews(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // 设置推荐状态
    @PostMapping("/rollins-waimao/news/{id}/featured")
    @ResponseBody
    public String setFeatured(@PathVariable Long id, @RequestParam boolean featured) {
        try {
            newsService.setFeatured(id, featured);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // 删除新闻
    @PostMapping("/rollins-waimao/news/{id}/delete")
    @ResponseBody
    public String deleteNews(@PathVariable Long id) {
        try {
            newsService.deleteNews(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // API接口 - 获取已发布的新闻列表
    @GetMapping("/api/news")
    @ResponseBody
    public Page<News> getPublishedNews(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);
        Page<News> result;

        if (keyword != null && !keyword.trim().isEmpty()) {
            result = newsService.searchPublishedNews(keyword, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            result = newsService.getPublishedNewsByCategory(category, pageable);
        } else {
            result = newsService.getPublishedNews(pageable);
        }
        // 多语言翻译
        i18nService.fillArticles(result.getContent(), i18nService.currentLang());
        return result;
    }

    // API接口 - 获取新闻详情
    @GetMapping("/api/news/{id}")
    @ResponseBody
    public News getNewsDetail(@PathVariable Long id) {
        Optional<News> newsOpt = newsService.findPublishedById(id);
        if (newsOpt.isPresent()) {
            newsService.incrementViewCount(id);
            News news = newsOpt.get();
            i18nService.fillArticle(news, i18nService.currentLang());
            return news;
        }
        return null;
    }

    // API接口 - 获取最新新闻（支持分类过滤）
    @GetMapping("/api/news/latest")
    @ResponseBody
    public List<News> getLatestNews(@RequestParam(defaultValue = "6") int limit,
                                    @RequestParam(required = false) String category) {
        List<News> list;
        if (category != null && !category.trim().isEmpty()) {
            list = newsService.getLatestNewsByCategory(category, limit);
        } else {
            list = newsService.getLatestNews(limit);
        }
        i18nService.fillArticles(list, i18nService.currentLang());
        return list;
    }

    // API接口 - 获取已发布新闻的分类列表
    @GetMapping("/api/news/categories")
    @ResponseBody
    public List<String> getPublishedCategories() {
        return newsService.getPublishedCategories();
    }

    // API接口 - 获取推荐新闻
    @GetMapping("/api/news/featured")
    @ResponseBody
    public List<News> getFeaturedNews() {
        List<News> list = newsService.getFeaturedNews();
        i18nService.fillArticles(list, i18nService.currentLang());
        return list;
    }

    // API接口 - 获取热门新闻
    @GetMapping("/api/news/popular")
    @ResponseBody
    public List<News> getPopularNews(@RequestParam(defaultValue = "5") int limit) {
        List<News> list = newsService.getPopularNews(limit);
        i18nService.fillArticles(list, i18nService.currentLang());
        return list;
    }
} 