package com.instrument.mp.config;

import com.instrument.common.lang.LanguageEnum;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 语言上下文工具类 — ThreadLocal + 请求级解析
 * 优先级: URL参数 ?lang=xx → Cookie lang → Accept-Language → 默认 zh_CN
 *
 * [改造] 所有硬编码语种字符串替换为 LanguageEnum 引用
 */
public class LanguageContext {

    private static final ThreadLocal<String> LANG_HOLDER = new ThreadLocal<>();

    /** [改造] DEFAULT_LANG 改为枚举引用 */
    public static final String DEFAULT_LANG = LanguageEnum.getDefault().getCode();

    /** 从当前请求解析语言并存入 ThreadLocal */
    public static void resolve(HttpServletRequest request) {
        String lang = null;
        // 1. URL 参数
        lang = request.getParameter("lang");
        // 2. Cookie
        if (lang == null || lang.isEmpty()) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie c : cookies) {
                    if ("lang".equals(c.getName())) {
                        lang = c.getValue();
                        break;
                    }
                }
            }
        }
        // 3. Accept-Language 请求头
        if (lang == null || lang.isEmpty()) {
            String header = request.getHeader("Accept-Language");
            if (header != null && !header.isEmpty()) {
                lang = header.split(",")[0].split(";")[0].trim();
            }
        }
        // 4. 默认
        if (lang == null || lang.isEmpty()) {
            lang = DEFAULT_LANG;
        }
        LANG_HOLDER.set(normalize(lang));
    }

    /** 获取当前请求语言；ThreadLocal 为空则从 RequestContextHolder 实时解析 */
    public static String get() {
        String lang = LANG_HOLDER.get();
        if (lang != null) return lang;

        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            resolve(attrs.getRequest());
            return LANG_HOLDER.get();
        }
        return DEFAULT_LANG;
    }

    /** 获取短语言代码 zh_CN→zh, en_US→en */
    public static String getShort() {
        LanguageEnum langEnum = LanguageEnum.getByCode(get());
        return langEnum.getShortCode();
    }

    /**
     * [改造] 归一化 langCode 为标准格式，与 LanguageEnum code 完全对齐
     * 兼容: zh→zh_CN, en→en_US, fr→fr_FR, de→de_DE,
     *       ja→ja_JP, ko→ko_KR, pt→pt_PT, es→es_ES, it→it_IT,
     *       zh-cn→zh_CN, FR-fr→fr_FR, EN→en_US
     */
    public static String normalize(String raw) {
        // 直接委托枚举的 getByCode 方法完成归一化
        return LanguageEnum.getByCode(raw).getCode();
    }

    /** 获取归一化后的当前请求语言 */
    public static String getNormalized() {
        return normalize(get());
    }

    // ============ [新增] 快捷方法 ============

    /** 获取默认语种编码 */
    public static String getDefaultLang() {
        return DEFAULT_LANG;
    }

    /** 判断当前请求语种是否在支持列表内 */
    public static boolean isCurrentLangSupported() {
        return LanguageEnum.isSupported(get());
    }

    /** 请求结束后清理 */
    public static void clear() {
        LANG_HOLDER.remove();
    }
}
