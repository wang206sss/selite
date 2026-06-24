package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.entity.News;
import com.instrument.service.CategoryService;
import com.instrument.service.I18nService;
import com.instrument.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class NewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private I18nService i18nService;

    // 前台新闻列表页面
    @GetMapping("/news")
    public String newsList(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "8") int size,
                          @RequestParam(required = false) String category,
                          @RequestParam(required = false) String keyword,
                          Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<News> newsPage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            newsPage = newsService.searchPublishedNews(keyword, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            newsPage = newsService.getPublishedNewsByCategory(category, pageable);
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
        model.addAttribute("categories", newsService.getAllCategories());
        List<News> popularNews = newsService.getPopularNews(5);
        i18nService.fillArticles(popularNews, i18nService.currentLang());
        model.addAttribute("popularNews", popularNews);

        // 每个分类的文章数量
        java.util.Map<String, Long> categoryCounts = new java.util.LinkedHashMap<>();
        for (String cat : newsService.getAllCategories()) {
            categoryCounts.put(cat, newsService.getPublishedNewsCountByCategory(cat));
        }
        model.addAttribute("categoryCounts", categoryCounts);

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
            // 多语言填充
            i18nService.fillArticle(news, i18nService.currentLang());
            model.addAttribute("news", news);
            // 分类描述
            if (news.getCategory() != null) {
                String desc = categoryService.getCategoryDescription(news.getCategory(), Category.CategoryType.NEWS_CATEGORY);
                model.addAttribute("categoryDescription", desc);
            }
            // 同分类推荐新闻（排除当前）
            if (news.getCategory() != null) {
                Pageable relatedPageable = PageRequest.of(0, 3);
                Page<News> relatedPage = newsService.getPublishedNewsByCategory(news.getCategory(), relatedPageable);
                List<News> relatedNews = relatedPage.getContent().stream()
                        .filter(n -> !n.getId().equals(id))
                        .collect(java.util.stream.Collectors.toList());
                i18nService.fillArticles(relatedNews, i18nService.currentLang());
                model.addAttribute("relatedNews", relatedNews);
            }
            return "news-detail";
        }
        return "redirect:/news";
    }

    // 后台新闻管理列表页面
    @GetMapping("/admin/news")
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
    @GetMapping("/admin/news/new")
    public String newNewsForm(Model model) {
        model.addAttribute("news", new News());
        model.addAttribute("categories", newsService.getAllCategories());
        model.addAttribute("activePage", "news");
        return "admin/news-form";
    }

    // 后台新闻编辑页面
    @GetMapping("/admin/news/{id}/edit")
    public String editNewsForm(@PathVariable Long id, Model model) {
        Optional<News> newsOpt = newsService.findById(id);
        if (newsOpt.isPresent()) {
            model.addAttribute("news", newsOpt.get());
            model.addAttribute("categories", newsService.getAllCategories());
            model.addAttribute("activePage", "news");
            return "admin/news-form";
        }
        return "redirect:/admin/news-management";
    }

    // 保存新闻
    @PostMapping("/admin/news")
    public String saveNews(@ModelAttribute News news) {
        newsService.saveNews(news);
        return "redirect:/admin/news-management";
    }

    // 发布新闻
    @PostMapping("/admin/news/{id}/publish")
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
    @PostMapping("/admin/news/{id}/unpublish")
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
    @PostMapping("/admin/news/{id}/featured")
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
    @PostMapping("/admin/news/{id}/delete")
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
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return newsService.searchPublishedNews(keyword, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            return newsService.getPublishedNewsByCategory(category, pageable);
        } else {
            return newsService.getPublishedNews(pageable);
        }
    }

    // API接口 - 获取新闻详情
    @GetMapping("/api/news/{id}")
    @ResponseBody
    public News getNewsDetail(@PathVariable Long id) {
        Optional<News> newsOpt = newsService.findPublishedById(id);
        if (newsOpt.isPresent()) {
            newsService.incrementViewCount(id);
            return newsOpt.get();
        }
        return null;
    }

    // API接口 - 获取最新新闻（支持分类过滤）
    @GetMapping("/api/news/latest")
    @ResponseBody
    public List<News> getLatestNews(@RequestParam(defaultValue = "6") int limit,
                                    @RequestParam(required = false) String category) {
        if (category != null && !category.trim().isEmpty()) {
            return newsService.getLatestNewsByCategory(category, limit);
        }
        return newsService.getLatestNews(limit);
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
        return newsService.getFeaturedNews();
    }

    // API接口 - 获取热门新闻
    @GetMapping("/api/news/popular")
    @ResponseBody
    public List<News> getPopularNews(@RequestParam(defaultValue = "5") int limit) {
        return newsService.getPopularNews(limit);
    }
} 