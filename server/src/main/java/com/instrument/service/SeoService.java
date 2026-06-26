package com.instrument.service;

import com.instrument.entity.SeoConfig;
import com.instrument.repository.SeoConfigRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SeoService {

    private final SeoConfigRepository repo;
    private I18nService i18nService;

    public SeoService(SeoConfigRepository repo) {
        this.repo = repo;
    }

    /** 延迟注入 I18nService（避免循环依赖） */
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setI18nService(I18nService i18nService) {
        this.i18nService = i18nService;
    }

    /** 获取所有 SEO 配置 */
    public List<SeoConfig> findAll() {
        return repo.findAll();
    }

    /** 根据 pagePath 获取配置 */
    public Optional<SeoConfig> findByPagePath(String pagePath) {
        return repo.findByPagePath(pagePath);
    }

    /** 保存配置 */
    public SeoConfig save(SeoConfig config) {
        return repo.save(config);
    }

    /** 批量保存 */
    public void saveAll(List<SeoConfig> configs) {
        repo.saveAll(configs);
    }

    /** 初始化默认 SEO 配置（首次启动时调用） */
    public void initDefaults() {
        if (repo.count() > 0) return;

        List<SeoConfig> defaults = new ArrayList<>();
        defaults.add(new SeoConfig("home", "首页", "罗林斯乐器 - 专业萨克斯品牌 | ROLLINS Saxophone"));
        defaults.get(0).setDescription("罗林斯(Rollins)乐器 — 专业萨克斯制造商，提供高音/中音/次中音/上低音萨克斯及配件。品质乐器，卓越音色。");
        defaults.get(0).setKeywords("萨克斯,萨克斯品牌,罗林斯,ROLLINS,萨克斯价格,萨克斯选购");
        defaults.get(0).setPriority(1.0);
        defaults.get(0).setChangefreq("daily");

        defaults.add(new SeoConfig("products", "产品列表", "萨克斯产品 - {{category}} | 罗林斯乐器"));
        defaults.get(1).setDescription("罗林斯乐器产品中心 — 精选高音/中音/次中音/上低音萨克斯，查看产品详情、价格和评价。");
        defaults.get(1).setKeywords("萨克斯产品,萨克斯型号,萨克斯价格,高音萨克斯,中音萨克斯");
        defaults.get(1).setPriority(0.9);
        defaults.get(1).setChangefreq("daily");

        defaults.add(new SeoConfig("product-detail", "产品详情", "{{name}} - {{category}}萨克斯 | 罗林斯乐器"));
        defaults.get(2).setDescription("{{briefDescription}} 查看{{name}}的详细参数、规格、价格和用户评价。罗林斯乐器品质保证。");
        defaults.get(2).setKeywords("{{name}},萨克斯,{{category}},{{brand}}");
        defaults.get(2).setPriority(0.8);
        defaults.get(2).setChangefreq("weekly");

        defaults.add(new SeoConfig("yishujia", "艺术家", "萨克斯艺术家 - {{genre}} | 罗林斯乐器"));
        defaults.get(3).setDescription("罗林斯乐器签约萨克斯艺术家 — 汇集国内外知名萨克斯演奏家，了解他们的音乐历程和代表作品。");
        defaults.get(3).setKeywords("萨克斯艺术家,萨克斯演奏家,萨克斯大师,爵士萨克斯,古典萨克斯");
        defaults.get(3).setPriority(0.8);
        defaults.get(3).setChangefreq("weekly");

        defaults.add(new SeoConfig("artist-detail", "艺术家详情", "{{name}} - {{genre}} | 罗林斯乐器"));
        defaults.get(4).setDescription("萨克斯艺术家{{name}} — {{genre}}风格。了解TA的音乐历程、代表作品和精彩视频。");
        defaults.get(4).setKeywords("{{name}},萨克斯艺术家,{{genre}},萨克斯演奏");
        defaults.get(4).setPriority(0.7);
        defaults.get(4).setChangefreq("monthly");

        defaults.add(new SeoConfig("news", "新闻列表", "萨克斯资讯 - {{category}} | 罗林斯乐器"));
        defaults.get(5).setDescription("罗林斯乐器新闻中心 — 萨克斯行业资讯、产品发布、技巧分享，掌握最新萨克斯动态。");
        defaults.get(5).setKeywords("萨克斯新闻,萨克斯资讯,萨克斯技巧,乐器行业");
        defaults.get(5).setPriority(0.8);
        defaults.get(5).setChangefreq("daily");

        defaults.add(new SeoConfig("news-detail", "新闻详情", "{{title}} | 罗林斯乐器"));
        defaults.get(6).setDescription("{{summary}}");
        defaults.get(6).setKeywords("{{title}},萨克斯,罗林斯乐器");
        defaults.get(6).setPriority(0.6);
        defaults.get(6).setChangefreq("monthly");

        defaults.add(new SeoConfig("about", "关于我们", "关于罗林斯乐器 - 品牌故事 | ROLLINS Saxophone"));
        defaults.get(7).setDescription("罗林斯乐器专注于萨克斯研发与制造，以卓越品质和音色赢得全球音乐家的信赖。了解我们的品牌历程。");
        defaults.get(7).setKeywords("罗林斯,ROLLINS,萨克斯品牌,乐器品牌,品牌故事");
        defaults.get(7).setPriority(0.6);
        defaults.get(7).setChangefreq("monthly");

        defaults.add(new SeoConfig("contact", "联系我们", "联系我们 - 罗林斯乐器"));
        defaults.get(8).setDescription("联系罗林斯乐器 — 产品咨询、售后服务、合作洽谈。电话、邮箱、在线留言。");
        defaults.get(8).setIncludeInSitemap(true);
        defaults.get(8).setPriority(0.4);
        defaults.get(8).setChangefreq("yearly");

        defaults.add(new SeoConfig("anti-counterfeit", "防伪查询", "防伪验证查询 | 罗林斯乐器"));
        defaults.get(9).setDescription("罗林斯乐器防伪查询系统 — 输入产品序列号验证真伪，保障您的权益。");
        defaults.get(9).setPriority(0.5);
        defaults.get(9).setChangefreq("yearly");

        defaults.add(new SeoConfig("search", "搜索", "搜索 - {{keyword}} | 罗林斯乐器"));
        defaults.get(10).setPriority(0.3);
        defaults.get(10).setIncludeInSitemap(false);

        defaults.add(new SeoConfig("privacy", "隐私政策", "隐私政策 | 罗林斯乐器"));
        defaults.get(11).setPriority(0.2);
        defaults.get(11).setChangefreq("yearly");

        defaults.add(new SeoConfig("terms", "使用条款", "使用条款 | 罗林斯乐器"));
        defaults.get(12).setPriority(0.2);
        defaults.get(12).setChangefreq("yearly");

        repo.saveAll(defaults);
    }

    /** 解析模板占位符 {{key}} → value */
    public String resolve(String template, Map<String, String> vars) {
        if (template == null) return "";
        String result = template;
        for (Map.Entry<String, String> e : vars.entrySet()) {
            if (e.getValue() != null) {
                result = result.replace("{{" + e.getKey() + "}}", e.getValue());
            }
        }
        // 清理未替换的占位符
        return result.replaceAll("\\{\\{[^}]+\\}\\}", "").replaceAll("\\s+-\\s+$", "").trim();
    }

    /** 解析 + 根据当前语言翻译 */
    public String resolveAndTranslate(String template, Map<String, String> vars) {
        String resolved = resolve(template, vars);
        if (i18nService == null || resolved.isEmpty()) return resolved;
        String lang = i18nService.currentLang();
        if ("zh".equals(lang)) return resolved;
        return i18nService.translateText(resolved, lang);
    }
}