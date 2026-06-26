package com.instrument.controller;

import com.instrument.entity.*;
import com.instrument.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class SitemapController {

    @Autowired private SeoService seoService;
    @Autowired private ProductService productService;
    @Autowired private NewsService newsService;
    @Autowired private ArtistService artistService;
    @Autowired private CategoryService categoryService;

    private static final String BASE_URL = "https://www.rollinssax.com";

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String sitemap() {
        StringBuilder sb = new StringBuilder(8192);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");

        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 静态页面 — 从 SEO 配置读取
        for (SeoConfig cfg : seoService.findAll()) {
            if (cfg.getIncludeInSitemap() == null || !cfg.getIncludeInSitemap()) continue;
            if (cfg.getPagePath().contains("-detail") || "search".equals(cfg.getPagePath())) continue; // 动态页面单独处理
            appendUrl(sb, BASE_URL + "/" + ("home".equals(cfg.getPagePath()) ? "" : cfg.getPagePath()),
                    cfg.getPriority(), cfg.getChangefreq(), null);
        }

        // 产品列表 + 详情
        appendUrl(sb, BASE_URL + "/products", 0.9, "daily", null);
        for (Product p : productService.getAllProducts()) {
            appendUrl(sb, BASE_URL + "/products/" + p.getId(),
                    calcPriority(p.getUpdatedAt()), "weekly", p.getUpdatedAt());
        }

        // 艺术家列表 + 详情
        appendUrl(sb, BASE_URL + "/yishujia", 0.8, "weekly", null);
        for (Artist a : artistService.getVisibleArtists()) {
            appendUrl(sb, BASE_URL + "/artist/" + a.getId(), 0.7, "monthly", null);
        }

        // 新闻列表 + 详情
        appendUrl(sb, BASE_URL + "/news", 0.8, "daily", null);
        for (News n : newsService.getPublishedNews(PageRequest.of(0, 200)).getContent()) {
            appendUrl(sb, BASE_URL + "/news/" + n.getId(),
                    calcPriority(n.getPublishDate()), "monthly", n.getPublishDate());
        }

        // 分类页面
        for (String cat : categoryService.getCategoriesByType(Category.CategoryType.PRODUCT_CATEGORY)) {
            appendUrl(sb, BASE_URL + "/products?category=" + cat, 0.6, "weekly", null);
        }

        sb.append("</urlset>");
        return sb.toString();
    }

    @GetMapping(value = "/robots.txt", produces = "text/plain")
    @ResponseBody
    public String robots() {
        return "User-agent: *\n" +
               "Allow: /\n" +
               "Sitemap: " + BASE_URL + "/sitemap.xml\n" +
               "Disallow: /rollins-waimao/\n" +
               "Disallow: /api/\n" +
               "Disallow: /h2-console/\n";
    }

    private void appendUrl(StringBuilder sb, String loc, Double priority, String changefreq, Object date) {
        sb.append("  <url>\n");
        sb.append("    <loc>").append(escapeXml(loc)).append("</loc>\n");
        if (priority != null) sb.append("    <priority>").append(priority).append("</priority>\n");
        if (changefreq != null) sb.append("    <changefreq>").append(changefreq).append("</changefreq>\n");
        if (date != null) {
            String d = date instanceof String ? (String) date : date.toString();
            if (d.length() >= 10) sb.append("    <lastmod>").append(d.substring(0, 10)).append("</lastmod>\n");
        }
        sb.append("  </url>\n");
    }

    private double calcPriority(Object date) {
        if (date == null) return 0.6;
        try {
            String d = date.toString().substring(0, 10);
            // 近30天 → 0.9, 近90天 → 0.7, 否则 → 0.5
            long days = java.time.temporal.ChronoUnit.DAYS.between(
                java.time.LocalDate.parse(d), java.time.LocalDate.now());
            return days < 30 ? 0.9 : days < 90 ? 0.7 : 0.5;
        } catch (Exception e) { return 0.6; }
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}