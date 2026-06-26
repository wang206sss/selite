package com.instrument.config;

import com.instrument.entity.SeoConfig;
import com.instrument.service.SeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.*;

/**
 * 全局 ControllerAdvice — 为每个模板请求自动注入 SEO 默认值。
 * 各 Controller 可以覆盖 model 中的 seoTitle / seoDescription / seoKeywords。
 */
@ControllerAdvice
public class SeoModelAdvice {

    @Autowired
    private SeoService seoService;

    /** 页面路径→SEO配置的缓存 */
    private final Map<String, SeoConfig> cache = new LinkedHashMap<>();

    @ModelAttribute
    public void addSeoDefaults(Model model) {
        // 如果 controller 已经手动设置了，保留覆盖值
        if (!model.containsAttribute("seoTitle")) {
            model.addAttribute("seoTitle", "罗林斯乐器 - 专业萨克斯品牌");
        }
        if (!model.containsAttribute("seoDescription")) {
            model.addAttribute("seoDescription", "罗林斯(Rollins)乐器 — 专业萨克斯制造商，提供高品质萨克斯及配件。");
        }
        if (!model.containsAttribute("seoKeywords")) {
            model.addAttribute("seoKeywords", "萨克斯,罗林斯,ROLLINS,乐器");
        }
        if (!model.containsAttribute("seoOgImage")) {
            model.addAttribute("seoOgImage", "");
        }
    }

    /** 根据 pagePath 获取 SEO 配置（带简单缓存） */
    public SeoConfig getSeoConfig(String pagePath) {
        return cache.computeIfAbsent(pagePath, k ->
            seoService.findByPagePath(k).orElse(null)
        );
    }

    /** 清除缓存 */
    public void clearCache() {
        cache.clear();
    }
}