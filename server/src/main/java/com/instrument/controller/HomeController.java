package com.instrument.controller;

import com.instrument.entity.Comment;
import com.instrument.entity.News;
import com.instrument.entity.Product;
import com.instrument.repository.CommentRepository;
import com.instrument.service.I18nService;
import com.instrument.service.NewsService;
import com.instrument.service.ProductService;
import com.instrument.service.SeoService;
import com.instrument.service.SocialLinkService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CommentRepository commentRepository;
    private final NewsService newsService;
    private final SocialLinkService socialLinkService;
    private final I18nService i18nService;
    private final SeoService seoService;

    public HomeController(ProductService productService, CommentRepository commentRepository, NewsService newsService,
                          SocialLinkService socialLinkService, I18nService i18nService, SeoService seoService) {
        this.productService = productService;
        this.commentRepository = commentRepository;
        this.newsService = newsService;
        this.socialLinkService = socialLinkService;
        this.i18nService = i18nService;
        this.seoService = seoService;
    }

    // Spring Security 的 loginProcessingUrl 只处理 POST，GET /login 重定向到登录页
    @GetMapping("/login")
    public String loginRedirect() {
        return "redirect:/auth/login";
    }

    // 隐藏管理后台入口 — 扫描 /admin 及其子路径全部跳首页，不暴露任何信息
    @GetMapping("/admin")
    public String adminRedirect() {
        return "redirect:/";
    }

    @RequestMapping("/admin/**")
    public String adminCatchAll() {
        return "redirect:/";
    }

    @GetMapping("/")
    public String home(Model model) {
        // 获取推荐产品展示在首页（最多6个）
        List<Product> featuredProducts = productService.getFeaturedProducts();
        if (featuredProducts.size() > 6) featuredProducts = featuredProducts.subList(0, 6);
        String lang = i18nService.currentLang();
        i18nService.fillProducts(featuredProducts, lang);
        model.addAttribute("featuredProducts", featuredProducts);

        // 随机选一个产品作为hero区域展示
        List<Product> allProducts = productService.getAllProducts();
        if (!allProducts.isEmpty()) {
            int randomIndex = (int) (Math.random() * allProducts.size());
            Product heroProduct = allProducts.get(randomIndex);
            i18nService.fillProduct(heroProduct, lang);
            model.addAttribute("heroProduct", heroProduct);
            if (heroProduct.getOriginalPrice() > 0 && heroProduct.getOriginalPrice() > heroProduct.getPrice()) {
                int discountPercent = (int) Math.round((1 - heroProduct.getPrice() / heroProduct.getOriginalPrice()) * 100);
                model.addAttribute("heroDiscount", discountPercent);
            }
        }

        // 取全部已发布产品评价，前端随机展示6条+换一批
        List<Comment> allReviews = new ArrayList<>(commentRepository
            .findByTargetTypeOrderByCreateTimeDesc("product", Pageable.unpaged())
            .filter(c -> "PUBLISHED".equals(c.getStatus()))
            .toList());
        Collections.shuffle(allReviews);
        List<Map<String, Object>> reviewList = new ArrayList<>();
        for (Comment c : allReviews) {
            Product p = productService.getProductById(c.getTargetId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("author", c.getAuthor());
            item.put("content", c.getContent());
            item.put("rating", c.getRating() != null ? c.getRating() : 5);
            item.put("userType", c.getUserType() != null ? c.getUserType() : "guest");
            item.put("productId", p != null ? p.getId() : null);
            item.put("productName", p != null ? p.getName() : null);
            reviewList.add(item);
        }
        // 新闻资讯板块数据
        // 左侧：所有最新文章（默认"全部"标签）
        List<Map<String, Object>> allLatestNews = new ArrayList<>();
        List<News> latestNews = newsService.getLatestNews(5);
        for (News n : latestNews) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", n.getId());
            item.put("title", n.getTitle());
            item.put("summary", n.getSummary() != null ? n.getSummary() : "");
            item.put("category", n.getCategory());
            item.put("imageUrl", n.getImageUrl());
            item.put("publishDate", n.getPublishDate());
            item.put("viewCount", n.getViewCount());
            allLatestNews.add(item);
        }
        model.addAttribute("allLatestNews", allLatestNews);

        // 分类列表（供Tab切换）
        List<String> categories = newsService.getPublishedCategories();
        if (categories.isEmpty()) {
            categories = newsService.getAllCategories();
        }
        model.addAttribute("newsCategoryList", categories);

        // 右侧：热门新闻（按浏览量）
        List<Map<String, Object>> hotNews = new ArrayList<>();
        List<News> popular = newsService.getPopularNews(6);
        for (News n : popular) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", n.getId());
            item.put("title", n.getTitle());
            item.put("summary", n.getSummary() != null ? n.getSummary() : "");
            item.put("category", n.getCategory());
            item.put("imageUrl", n.getImageUrl());
            item.put("publishDate", n.getPublishDate());
            item.put("viewCount", n.getViewCount());
            hotNews.add(item);
        }
        model.addAttribute("hotNews", hotNews);

        // 社交链接（供首页和footer使用）
        model.addAttribute("socialLinks", socialLinkService.getVisible());

        // SEO
        var cfg = seoService.findByPagePath("home").orElse(null);
        if (cfg != null) {
            model.addAttribute("seoTitle", cfg.getTitleTemplate() != null ? cfg.getTitleTemplate() : "罗林斯乐器 - 专业萨克斯品牌");
            model.addAttribute("seoDescription", cfg.getDescription() != null ? cfg.getDescription() : "");
            model.addAttribute("seoKeywords", cfg.getKeywords() != null ? cfg.getKeywords() : "");
        }

        return "index";
    }

    // 新闻页面由NewsController处理
    // @GetMapping("/news")
    // public String news() {
    //     return "news";
    // }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/anti-counterfeit")
    public String antiCounterfeit() {
        return "anti-counterfeit";
    }

    // 已迁移至ContactController，注释冲突的映射方法
    /*@GetMapping("/contact")
    public String contact() {
        return "contact";
    }*/

    @GetMapping("/articles/{id}")
    public String article(@PathVariable String id) {
        return "article-" + id;
    }

    // 已迁移至ArtistController，注释冲突的映射方法
    /*@GetMapping("/yishujia")
    public String yishujia() {
        return "yishujia";
    }*/

    @GetMapping("/executive-detail")
    public String executiveDetail() {
        return "executive-detail";
    }

    @GetMapping("/authentication")
    public String authentication() {
        return "authentication";
    }

    @GetMapping("/company-profile")
    public String companyProfile() {
        return "company-profile";
    }

    @GetMapping("/privacy")
    public String privacy() { return "privacy"; }

    @GetMapping("/terms")
    public String terms() { return "terms"; }

    @GetMapping("/shipping")
    public String shipping() { return "shipping"; }

    @GetMapping("/returns")
    public String returns() { return "returns"; }

    @GetMapping("/sitemap")
    public String sitemap() { return "sitemap"; }

}