package com.instrument.mp.service;

import com.instrument.common.lang.LanguageEnum;
import com.instrument.mp.entity.CategoryI18n;
import com.instrument.mp.mapper.CategoryI18nMapper;
import com.instrument.mp.config.LanguageContext;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 分类多语言服务 — 按当前语种填充分类名称，含降级逻辑
 */
@Service
public class CategoryI18nService {

    private final CategoryI18nMapper mapper;

    public CategoryI18nService(CategoryI18nMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 批量填充分类名称 — 原地修改传入的 name 字段
     * @param categories List<Map/Entity> 需要包含 id 和 name 字段
     * @param langCode   目标语言
     */
    public void fillCategories(List<Map<String, Object>> categories, String langCode) {
        if (categories == null || categories.isEmpty()) return;
        if (LanguageEnum.getDefault().getCode().equals(langCode)) return;

        // 收集ID
        List<Long> ids = categories.stream()
                .map(c -> ((Number) c.get("id")).longValue())
                .collect(Collectors.toList());

        List<CategoryI18n> i18nList = mapper.selectByCategoryIdsAndLangs(
                ids, List.of(langCode, LanguageEnum.getDefault().getCode()));

        Map<Long, List<CategoryI18n>> grouped = i18nList.stream()
                .collect(Collectors.groupingBy(CategoryI18n::getCategoryId));

        for (Map<String, Object> c : categories) {
            Long cid = ((Number) c.get("id")).longValue();
            List<CategoryI18n> candidates = grouped.get(cid);
            if (candidates == null || candidates.isEmpty()) continue;

            CategoryI18n best = candidates.stream()
                    .filter(i -> langCode.equals(i.getLangCode())).findFirst()
                    .orElse(candidates.stream()
                            .filter(i -> LanguageEnum.getDefault().getCode().equals(i.getLangCode()))
                            .findFirst().orElse(candidates.get(0)));

            if (best.getName() != null) c.put("name", best.getName());
        }
    }
}
