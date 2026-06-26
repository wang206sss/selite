package com.instrument.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.instrument.entity.TranslationCache;
import com.instrument.entity.TranslationConfig;
import com.instrument.repository.TranslationCacheRepository;
import com.instrument.repository.TranslationConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service("tr")
public class TranslationService {
    private static final Logger log = LoggerFactory.getLogger(TranslationService.class);
    private static final String MYMEMORY_API = "https://api.mymemory.translated.net/get";
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private TranslationCacheRepository cacheRepo;

    @Autowired
    private TranslationConfigRepository configRepo;

    @Autowired(required = false)
    private LocaleResolver localeResolver;

    @Value("${translation.enabled:true}")
    private boolean enabled;

    /**
     * 翻译文本到当前请求的语言
     * 在 Thymeleaf 中通过 ${@tr.t(text)} 调用
     * 自动处理纯文本和HTML内容
     */
    public String t(String text) {
        if (text == null || text.isEmpty() || !enabled) return text;
        if (!containsChinese(text)) return text;

        String targetLang = getCurrentLang();
        if ("zh".equals(targetLang)) return text;

        // HTML内容：先去掉标签翻译，再包装为纯文本段落
        if (text.contains("<") && text.contains(">")) {
            return translateHtml(text, targetLang);
        }
        return translate(text, "zh", targetLang);
    }

    /**
     * 翻译HTML内容 — 去掉标签后逐段翻译
     */
    private String translateHtml(String html, String targetLang) {
        // 移除HTML标签，保留文本（同时去除SVG/XML自闭合标签）
        String plain = html.replaceAll("<[^>]+>", "\n").replaceAll("&nbsp;", " ")
                .replaceAll("&lt;", "<").replaceAll("&gt;", ">")
                .replaceAll("&amp;", "&").replaceAll("&quot;", "\"");
        // 按段落分割，翻译每段
        String[] paragraphs = plain.split("\\n+");
        StringBuilder result = new StringBuilder();
        for (String p : paragraphs) {
            String trimmed = p.trim();
            if (trimmed.isEmpty()) continue;
            if (!containsChinese(trimmed)) {
                result.append("<p>").append(trimmed).append("</p>");
                continue;
            }
            String translated = translate(trimmed, "zh", targetLang);
            if (translated != null) {
                translated = cleanTranslation(translated);
            }
            result.append("<p>").append(translated != null ? translated : trimmed).append("</p>");
        }
        return result.length() > 0 ? result.toString() : html;
    }

    /** 清理翻译结果中的API残留碎片（SVG/XML标签等） */
    private String cleanTranslation(String text) {
        if (text == null) return null;
        // 移除自闭合XML标签 <xxx .../>
        text = text.replaceAll("<\\w+[^>]*/>", "");
        // 移除成对的空标签 <xxx ...></xxx>
        text = text.replaceAll("<\\w+[^>]*>\\s*</\\w+>", "");
        return text.trim();
    }

    private static final int MAX_CHUNK_LENGTH = 4000;

    /**
     * 指定源语言和目标语言翻译（支持长文本自动分块）
     */
    public String translate(String text, String sourceLang, String targetLang) {
        if (text == null || text.isEmpty()) return text;

        // 短文本直接翻译
        if (text.length() <= MAX_CHUNK_LENGTH) {
            return translateChunk(text, sourceLang, targetLang);
        }

        // 长文本按句子边界分块翻译
        StringBuilder result = new StringBuilder();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + MAX_CHUNK_LENGTH, text.length());
            // 尽量在句子边界断开（。！？\n）
            if (end < text.length()) {
                for (int i = end; i > start + MAX_CHUNK_LENGTH / 2; i--) {
                    char c = text.charAt(i);
                    if (c == '。' || c == '！' || c == '？' || c == '\n' || c == '.' || c == '!' || c == '?') {
                        end = i + 1;
                        break;
                    }
                }
            }
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                String translated = translateChunk(chunk, sourceLang, targetLang);
                result.append(translated != null ? translated : chunk);
            }
            start = end;
        }
        return result.length() > 0 ? result.toString() : text;
    }

    /** 翻译单个分块（查缓存 → AI → MyMemory） */
    private String translateChunk(String text, String sourceLang, String targetLang) {
        // 1. 查缓存
        String hash = TranslationCache.hash(text, sourceLang);
        Optional<TranslationCache> cached = cacheRepo.findBySourceHashAndTargetLang(hash, targetLang);
        if (cached.isPresent()) {
            return cleanTranslation(cached.get().getTranslatedText());
        }

        // 2. 优先使用AI翻译
        String translated = callAI(text, sourceLang, targetLang);
        if (translated != null) {
            translated = cleanTranslation(translated);
            cacheTranslation(text, sourceLang, targetLang, translated);
            return translated;
        }

        // 3. 兜底 MyMemory
        translated = callMyMemory(text, sourceLang, targetLang);
        if (translated != null) {
            translated = cleanTranslation(translated);
            cacheTranslation(text, sourceLang, targetLang, translated);
            return translated;
        }

        return text;
    }

    private void cacheTranslation(String text, String sourceLang, String targetLang, String translated) {
        try {
            TranslationCache cache = new TranslationCache(text, sourceLang, targetLang, translated);
            cacheRepo.save(cache);
            log.info("[tr] Cached: '{}' -> '{}'", text, translated);
        } catch (Exception e) {
            log.warn("[tr] Failed to save cache: {}", e.getMessage());
        }
    }

    // ===== AI 翻译 =====

    /** 调用配置的AI API翻译，失败返回null */
    private String callAI(String text, String sourceLang, String targetLang) {
        TranslationConfig config = configRepo.findFirstByEnabledTrue().orElse(null);
        if (config == null || !config.isEnabled()) {
            log.info("[tr] AI translation not configured, skipping");
            return null;
        }
        if (config.getApiUrl() == null || config.getApiUrl().isBlank()
                || config.getApiKey() == null || config.getApiKey().isBlank()) {
            log.warn("[tr] AI config is enabled but API URL or Key is empty");
            return null;
        }

        try {
            if ("DEEPL".equalsIgnoreCase(config.getApiType())) {
                return callDeepL(text, sourceLang, targetLang, config);
            } else {
                return callOpenAI(text, sourceLang, targetLang, config);
            }
        } catch (Exception e) {
            log.warn("[tr] AI API call failed: {}", e.getMessage());
            return null;
        }
    }

    /** OpenAI 兼容接口 (ChatGPT / Claude API / 各类代理) */
    private String callOpenAI(String text, String sourceLang, String targetLang, TranslationConfig config) throws Exception {
        String langName = getLangName(targetLang);
        String systemPrompt = "You are a professional translator. Translate the following text from Chinese to " + langName
                + ". Only return the translated text, nothing else. Keep proper nouns like brand names unchanged.";

        Map<String, Object> body = Map.of(
            "model", config.getModel() != null ? config.getModel() : "gpt-4o-mini",
            "messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", text)
            ),
            "temperature", 0.3,
            "max_tokens", 500
        );

        String json = mapper.writeValueAsString(body);
        log.info("[tr] Calling AI API (OpenAI): '{}' ({}→{})", text, sourceLang, targetLang);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(config.getApiUrl()))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + config.getApiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        log.info("[tr] AI API response: status={}", response.statusCode());

        if (response.statusCode() == 200) {
            JsonNode root = mapper.readTree(response.body());
            // OpenAI格式: choices[0].message.content
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                String result = choices.get(0).path("message").path("content").asText("");
                if (!result.isEmpty()) {
                    log.info("[tr] AI translated: '{}' -> '{}'", text, result);
                    return result.trim();
                }
            }
            log.warn("[tr] AI response unexpected format: {}", response.body().substring(0, Math.min(200, response.body().length())));
        } else {
            log.warn("[tr] AI API returned status {}", response.statusCode());
        }
        return null;
    }

    /** DeepL API */
    private String callDeepL(String text, String sourceLang, String targetLang, TranslationConfig config) throws Exception {
        String deeplSource = getDeepLLang(sourceLang);
        String deeplTarget = getDeepLLang(targetLang);
        String formBody = "text=" + URLEncoder.encode(text, StandardCharsets.UTF_8)
                + "&source_lang=" + deeplSource
                + "&target_lang=" + deeplTarget;

        log.info("[tr] Calling DeepL API: '{}' ({}→{})", text, deeplSource, deeplTarget);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(config.getApiUrl()))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "DeepL-Auth-Key " + config.getApiKey())
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        log.info("[tr] DeepL response: status={}", response.statusCode());

        if (response.statusCode() == 200) {
            JsonNode root = mapper.readTree(response.body());
            JsonNode translations = root.path("translations");
            if (translations.isArray() && translations.size() > 0) {
                String result = translations.get(0).path("text").asText("");
                if (!result.isEmpty()) {
                    log.info("[tr] DeepL translated: '{}' -> '{}'", text, result);
                    return result.trim();
                }
            }
        }
        return null;
    }

    private String getLangName(String code) {
        return switch (code) {
            case "zh" -> "Chinese";
            case "en" -> "English";
            case "ja" -> "Japanese";
            case "ko" -> "Korean";
            case "fr" -> "French";
            case "de" -> "German";
            case "es" -> "Spanish";
            case "pt" -> "Portuguese";
            case "it" -> "Italian";
            case "ru" -> "Russian";
            default -> "English";
        };
    }

    private String getDeepLLang(String code) {
        return switch (code) {
            case "zh" -> "ZH";
            case "en" -> "EN";
            case "ja" -> "JA";
            case "ko" -> "KO";
            case "fr" -> "FR";
            case "de" -> "DE";
            case "es" -> "ES";
            case "pt" -> "PT";
            case "it" -> "IT";
            case "ru" -> "RU";
            default -> "EN";
        };
    }

    /** MyMemory 免费版限制约500字符，超长自动分块 */
    private static final int MYMEMORY_CHUNK = 450;

    private String callMyMemory(String text, String sourceLang, String targetLang) {
        // 长文本拆分为小段逐段翻译
        if (text.length() > MYMEMORY_CHUNK) {
            StringBuilder sb = new StringBuilder();
            int start = 0;
            while (start < text.length()) {
                int end = Math.min(start + MYMEMORY_CHUNK, text.length());
                String chunk = text.substring(start, end).trim();
                if (!chunk.isEmpty()) {
                    String t = callMyMemorySingle(chunk, sourceLang, targetLang);
                    sb.append(t != null ? t : chunk);
                }
                start = end;
            }
            return sb.length() > 0 ? sb.toString() : null;
        }
        return callMyMemorySingle(text, sourceLang, targetLang);
    }

    private String callMyMemorySingle(String text, String sourceLang, String targetLang) {
        try {
            String langPair = URLEncoder.encode(sourceLang + "|" + targetLang, StandardCharsets.UTF_8);
            String query = "q=" + URLEncoder.encode(text, StandardCharsets.UTF_8)
                    + "&langpair=" + langPair
                    + "&de=" + URLEncoder.encode("rollins@rollinssax.com", StandardCharsets.UTF_8);
            String url = MYMEMORY_API + "?" + query;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = mapper.readTree(response.body());
                double match = root.path("responseData").path("match").asDouble(0);
                String translated = root.path("responseData").path("translatedText").asText("");
                if (!translated.isEmpty() && match > 0) {
                    return translated;
                }
            }
            if (response.statusCode() == 429) {
                log.warn("[tr] MyMemory rate limit EXCEEDED (429)");
            }
        } catch (Exception e) {
            log.warn("[tr] MyMemory API exception: {}", e.getMessage());
        }
        return null;
    }

    private String getCurrentLang() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null && localeResolver != null) {
                HttpServletRequest request = attrs.getRequest();
                Locale locale = localeResolver.resolveLocale(request);
                return locale.getLanguage();
            }
        } catch (Exception ignored) {}
        return "zh";
    }

    private boolean containsChinese(String text) {
        for (char c : text.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS) {
                return true;
            }
        }
        return false;
    }
}
