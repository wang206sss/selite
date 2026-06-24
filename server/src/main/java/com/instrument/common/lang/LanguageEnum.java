package com.instrument.common.lang;

import java.util.*;

/**
 * 语种枚举 — 统一管理所有支持语种
 * 后续新增语种只需追加枚举值，工具层自动兼容
 */
public enum LanguageEnum {

    ZH_CN("zh_CN", "简体中文", true),
    EN_US("en_US", "英语", false),
    FR_FR("fr_FR", "法语", false),
    DE_DE("de_DE", "德语", false),
    JA_JP("ja_JP", "日语", false),
    KO_KR("ko_KR", "韩语", false),
    PT_PT("pt_PT", "葡萄牙语", false),
    ES_ES("es_ES", "西班牙语", false),
    IT_IT("it_IT", "意大利语", false),
    RU_RU("ru_RU", "俄语", false);  // [新增] 第10种语种

    /** 标准语种编码（下划线格式，如 zh_CN） */
    private final String code;

    /** 两位简码（构造时自动从 code 截取，如 zh） */
    private final String shortCode;

    /** 中文显示名称 */
    private final String displayName;

    /** 是否默认语种 */
    private final boolean isDefault;

    LanguageEnum(String code, String displayName, boolean isDefault) {
        this.code = code;
        // 构造时自动截取，避免每次调用 substring 的不稳定性
        this.shortCode = code.contains("_") ? code.substring(0, code.indexOf("_")) : code;
        this.displayName = displayName;
        this.isDefault = isDefault;
    }

    // ============ 静态工具方法 ============

    private static final Map<String, LanguageEnum> CODE_MAP = new HashMap<>();
    private static final Set<String> ALL_CODES = new LinkedHashSet<>();
    private static LanguageEnum DEFAULT;

    static {
        for (LanguageEnum lang : values()) {
            CODE_MAP.put(lang.code, lang);
            CODE_MAP.put(lang.code.toLowerCase(), lang);   // 小写兼容
            CODE_MAP.put(lang.shortCode, lang);             // 自动注册简码映射
            ALL_CODES.add(lang.code);
            if (lang.isDefault) DEFAULT = lang;
        }
        // 无需手动维护简码映射表，构造时自动注册
    }

    /**
     * 根据编码匹配枚举，兼容：
     * - 标准编码: "zh_CN"
     * - 两位简码: "zh"
     * - 横杠格式: "zh-CN", "zh-cn"
     * - 大小写: "ZH_CN", "En_Us"
     * 匹配不到返回默认语种
     */
    public static LanguageEnum getByCode(String code) {
        if (code == null || code.isEmpty()) return DEFAULT;
        // 先转下划线
        String normalized = code.trim();
        if (normalized.contains("-")) {
            String[] parts = normalized.split("-");
            normalized = parts[0].toLowerCase() + "_" + parts[1].toUpperCase();
        }
        // 先精确匹配，再小写匹配，再简码匹配
        LanguageEnum result = CODE_MAP.get(normalized);
        if (result != null) return result;
        result = CODE_MAP.get(normalized.toLowerCase());
        if (result != null) return result;
        // 兜底：提取两位简码再试（兼容未在 CODE_MAP 中显式注册的语种变体）
        if (normalized.contains("_")) {
            String sc = normalized.substring(0, normalized.indexOf("_")).toLowerCase();
            result = CODE_MAP.get(sc);
        }
        return result != null ? result : DEFAULT;
    }

    /** 获取默认语种枚举 */
    public static LanguageEnum getDefault() {
        return DEFAULT;
    }

    /** 判断语种是否在支持列表内 */
    public static boolean isSupported(String code) {
        if (code == null) return false;
        return getByCode(code) != DEFAULT || DEFAULT.code.equalsIgnoreCase(code)
                || (code.contains("_") && DEFAULT.code.equalsIgnoreCase(
                    code.substring(0, code.indexOf("_")).toLowerCase() + "_" + code.substring(code.indexOf("_")+1)));
    }

    /** 返回所有支持的语种编码 */
    public static Set<String> getAllSupportedCodes() {
        return Collections.unmodifiableSet(ALL_CODES);
    }

    // ============ Getter ============

    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
    public boolean isDefault() { return isDefault; }
    public String getShortCode() { return shortCode; }
}
