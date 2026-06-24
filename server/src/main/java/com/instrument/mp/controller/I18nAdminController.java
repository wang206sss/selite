package com.instrument.mp.controller;

import com.instrument.common.lang.LanguageEnum;
import com.instrument.service.TranslationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

/**
 * 全量补翻接口 POST /api/mp/i18n/translate-all
 * 遍历商品/分类中文内容，调用 TranslationService 生成 9 种外语，纯 JdbcTemplate 操作
 */
@RestController
@RequestMapping("/api/mp/i18n")
public class I18nAdminController {
    private static final Logger log = LoggerFactory.getLogger(I18nAdminController.class);

    @Autowired private JdbcTemplate jdbc;
    @Autowired private TranslationService translationService;

    /** 9 种外语 */
    private static final List<LanguageEnum> TARGETS = Arrays.stream(LanguageEnum.values())
            .filter(l -> !l.isDefault()).toList();

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    /** 直接调 MyMemory API，TranslationService 失败时的兜底 */
    private String directTranslate(String text, String targetShortCode) {
        try {
            String url = "https://api.mymemory.translated.net/get?q="
                    + URLEncoder.encode(text, StandardCharsets.UTF_8)
                    + "&langpair=zh|" + targetShortCode + "&de=rollins@rollinssax.com";
            var req = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build();
            var resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(resp.body());
                double match = node.path("responseData").path("match").asDouble(0);
                String t = node.path("responseData").path("translatedText").asText("");
                if (!t.isEmpty() && match > 0) return t;
            }
        } catch (Exception ignored) {}
        return null;
    }

    /** 浏览器访问时显示操作页面 */
    @GetMapping("/translate-all")
    public String page() {
        return """
            <!DOCTYPE html><html><head><meta charset="UTF-8"><title>全量补翻</title>
            <script src="https://cdn.tailwindcss.com"></script></head>
            <body class="bg-gray-100 p-8 font-sans">
            <div class="max-w-xl mx-auto bg-white rounded-xl shadow p-8 text-center">
            <h1 class="text-2xl font-bold mb-4">全量补翻工具</h1>
            <p class="text-gray-500 mb-6">遍历所有商品/分类，调用 MyMemory API 翻译为 9 种外语<br>已存在的翻译会自动跳过（Upsert）</p>
            <button onclick="run()" id="btn" class="px-6 py-3 bg-yellow-500 text-white rounded-lg font-bold hover:bg-yellow-600 transition">开始翻译</button>
            <pre id="log" class="mt-6 bg-gray-900 text-green-400 p-4 rounded text-left text-sm h-64 overflow-y-auto"></pre>
            </div>
            <script>
            function log(msg) { document.getElementById('log').textContent += msg + '\\n'; }
            async function run() {
                var btn = document.getElementById('btn');
                btn.disabled = true; btn.textContent = '翻译中...';
                log('开始请求 POST /api/mp/i18n/translate-all ...');
                try {
                    var resp = await fetch('/api/mp/i18n/translate-all', { method: 'POST' });
                    var data = await resp.json();
                    log('完成! ok=' + data.ok + ' errors=' + data.errors + ' 耗时=' + data.elapsedSeconds + 's');
                } catch(e) { log('错误: ' + e.message); }
                btn.disabled = false; btn.textContent = '重新翻译';
            }
            </script></body></html>""";
    }

    @PostMapping("/translate-all")
    public ResponseEntity<Map<String, Object>> translateAll() {
        Map<String, Object> result = new LinkedHashMap<>();
        int ok = 0, errors = 0;
        List<String> errorDetails = new ArrayList<>();
        long start = System.currentTimeMillis();

        // === 1. 商品翻译 ===
        List<Map<String, Object>> products = jdbc.queryForList(
                "SELECT id, name, brief_description FROM products WHERE name IS NOT NULL AND name != ''");
        log.info("Products: {} × {} langs = {} calls", products.size(), TARGETS.size(), products.size() * TARGETS.size());

        for (Map<String, Object> p : products) {
            Long pid = ((Number) p.get("id")).longValue();
            String zhName = (String) p.get("name");
            String zhBrief = (String) p.get("brief_description");

            for (LanguageEnum t : TARGETS) {
                try {
                    String fullCode = t.getCode();
                    String apiCode = t.getShortCode();
                    // 先走 TranslationService，失败则直接调 API 兜底
                    String nameTrans = null;
                    try { nameTrans = translationService.translate(zhName, "zh", apiCode); } catch (Exception ex) {}
                    if (nameTrans == null || nameTrans.equals(zhName)) nameTrans = directTranslate(zhName, apiCode);
                    if (nameTrans == null) nameTrans = zhName; // 最终兜底原文

                    String briefTrans = null;
                    if (zhBrief != null && !zhBrief.isEmpty()) {
                        try { briefTrans = translationService.translate(zhBrief, "zh", apiCode); } catch (Exception ex) {}
                        if (briefTrans == null || briefTrans.equals(zhBrief)) briefTrans = directTranslate(zhBrief, apiCode);
                    }

                    // Upsert: 补上时间字段 (JPA表无默认值)
                    jdbc.update("INSERT INTO product_i18n (product_id, lang_code, name, brief, create_time, update_time) "
                            + "VALUES (?,?,?,?,NOW(),NOW()) "
                            + "ON DUPLICATE KEY UPDATE name=VALUES(name), brief=VALUES(brief)",
                            pid, fullCode, nameTrans, briefTrans);
                    ok++;
                } catch (Exception e) {
                    log.error("Product {} lang {}: {} — {}", pid, t.getCode(),
                            e.getClass().getSimpleName(), e.getMessage());
                    if (errorDetails.size() < 5) errorDetails.add("P"+pid+"|"+t.getCode()+":"+e.getClass().getSimpleName());
                    errors++;
                }
            }
        }

        // === 2. 分类翻译 ===
        List<Map<String, Object>> categories = jdbc.queryForList(
                "SELECT id, name FROM categories WHERE name IS NOT NULL AND name != ''");
        log.info("Categories: {} × {} langs", categories.size(), TARGETS.size());

        for (Map<String, Object> c : categories) {
            Long cid = ((Number) c.get("id")).longValue();
            String zhName = (String) c.get("name");

            for (LanguageEnum t : TARGETS) {
                try {
                    String fullCode = t.getCode();
                    String apiCode = t.getShortCode();
                    String nameTrans = translationService.translate(zhName, "zh", apiCode);

                    int exists = jdbc.queryForObject(
                            "SELECT COUNT(*) FROM category_i18n WHERE category_id=? AND lang_code=?",
                            Integer.class, cid, fullCode);
                    if (exists > 0) {
                        jdbc.update("UPDATE category_i18n SET name=? WHERE category_id=? AND lang_code=?",
                                nameTrans, cid, fullCode);
                    } else {
                        jdbc.update("INSERT INTO category_i18n (category_id, lang_code, name) VALUES (?,?,?)",
                                cid, fullCode, nameTrans);
                    }
                    ok++;
                } catch (Exception e) {
                    log.error("Category {} lang {}: {}", cid, t.getCode(), e.getMessage());
                    errors++;
                }
            }
        }

        long elapsed = (System.currentTimeMillis() - start) / 1000;
        result.put("code", 200);
        result.put("message", "完成");
        result.put("ok", ok);
        result.put("errors", errors);
        result.put("elapsedSeconds", elapsed);
        if (!errorDetails.isEmpty()) result.put("firstErrors", errorDetails);
        log.info("translate-all: {} ok, {} errors, {}s", ok, errors, elapsed);
        return ResponseEntity.ok(result);
    }
}
