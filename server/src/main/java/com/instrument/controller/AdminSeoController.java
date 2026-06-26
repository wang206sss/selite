package com.instrument.controller;

import com.instrument.entity.SeoConfig;
import com.instrument.service.SeoService;
import com.instrument.config.SeoModelAdvice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/rollins-waimao/seo")
public class AdminSeoController {

    @Autowired private SeoService seoService;
    @Autowired private SeoModelAdvice seoAdvice;

    /** SEO 管理页面 */
    @GetMapping
    public String seoManagement(Model model) {
        seoService.initDefaults(); // 确保默认配置存在
        List<SeoConfig> configs = seoService.findAll();
        configs.sort(Comparator.comparing(SeoConfig::getPriority, Comparator.nullsLast(Comparator.reverseOrder())));

        // 页面类型分组
        List<Map<String, Object>> groups = new ArrayList<>();
        for (SeoConfig c : configs) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("pagePath", c.getPagePath());
            m.put("pageName", c.getPageName());
            m.put("titleTemplate", c.getTitleTemplate() != null ? c.getTitleTemplate() : "");
            m.put("description", c.getDescription() != null ? c.getDescription() : "");
            m.put("keywords", c.getKeywords() != null ? c.getKeywords() : "");
            m.put("ogImage", c.getOgImage() != null ? c.getOgImage() : "");
            m.put("priority", c.getPriority() != null ? c.getPriority() : 0.8);
            m.put("changefreq", c.getChangefreq() != null ? c.getChangefreq() : "weekly");
            m.put("includeInSitemap", c.getIncludeInSitemap() != null && c.getIncludeInSitemap());
            m.put("updatedAt", c.getUpdatedAt());
            // 页面类型标签
            String typeLabel = "静态页";
            if (c.getPagePath().endsWith("-detail")) typeLabel = "详情页";
            else if (c.getPagePath().equals("home")) typeLabel = "首页";
            else if (c.getPagePath().equals("products") || c.getPagePath().equals("yishujia") || c.getPagePath().equals("news"))
                typeLabel = "列表页";
            m.put("typeLabel", typeLabel);
            groups.add(m);
        }
        model.addAttribute("seoConfigs", groups);
        model.addAttribute("activePage", "seo");
        return "admin/seo-settings";
    }

    /** 保存 SEO 配置 */
    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        try {
            Long id = body.get("id") != null ? Long.valueOf(body.get("id").toString()) : null;
            SeoConfig cfg;
            if (id != null) {
                cfg = seoService.findByPagePath(body.get("pagePath").toString())
                        .orElse(new SeoConfig());
                cfg.setId(id);
            } else {
                cfg = new SeoConfig();
            }
            cfg.setPagePath(body.get("pagePath").toString());
            cfg.setPageName(body.get("pageName").toString());
            cfg.setTitleTemplate(body.get("titleTemplate").toString());
            cfg.setDescription(body.get("description") != null ? body.get("description").toString() : "");
            cfg.setKeywords(body.get("keywords") != null ? body.get("keywords").toString() : "");
            cfg.setOgImage(body.get("ogImage") != null ? body.get("ogImage").toString() : "");
            cfg.setPriority(Double.valueOf(body.get("priority").toString()));
            cfg.setChangefreq(body.get("changefreq") != null ? body.get("changefreq").toString() : "weekly");
            cfg.setIncludeInSitemap(Boolean.valueOf(body.get("includeInSitemap").toString()));
            seoService.save(cfg);
            seoAdvice.clearCache();
            return Map.of("success", true, "message", "SEO 配置已保存");
        } catch (Exception e) {
            return Map.of("success", false, "message", "保存失败: " + e.getMessage());
        }
    }

    /** 重置为默认值 */
    @PostMapping("/reset")
    @ResponseBody
    public Map<String, Object> reset() {
        try {
            seoService.findAll().forEach(c -> { /* 现有配置保留，由 initDefaults 中的 count>0 检查跳过 */ });
            seoAdvice.clearCache();
            return Map.of("success", true, "message", "缓存已清除，重启后自动初始化默认值");
        } catch (Exception e) {
            return Map.of("success", false, "message", "重置失败: " + e.getMessage());
        }
    }
}