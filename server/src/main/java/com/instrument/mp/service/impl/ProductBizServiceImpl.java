package com.instrument.mp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.common.lang.LanguageEnum;
import com.instrument.mp.config.LanguageContext;
import com.instrument.mp.dto.CreateProductDTO;
import com.instrument.mp.dto.ProductPageQuery;
import com.instrument.mp.dto.UpdateProductDTO;
import com.instrument.mp.entity.ProductLang;
import com.instrument.mp.entity.ProductMP;
import com.instrument.mp.mapper.ProductLangMapper;
import com.instrument.mp.mapper.ProductMPMapper;
import com.instrument.mp.service.ProductBizService;
import com.instrument.mp.vo.ProductDetailVO;
import com.instrument.mp.vo.ProductListVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductBizServiceImpl implements ProductBizService {

    private final ProductMPMapper productMapper;
    private final ProductLangMapper langMapper;

    public ProductBizServiceImpl(ProductMPMapper productMapper, ProductLangMapper langMapper) {
        this.productMapper = productMapper;
        this.langMapper = langMapper;
    }

    // ==================== 1. 新增商品 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateProductDTO dto) {
        // 1.1 写入主表
        ProductMP product = new ProductMP();
        BeanUtils.copyProperties(dto, product);
        product.setInStock(dto.getStockQuantity() > 0);
        productMapper.insert(product);

        // 1.2 批量写入附表
        if (dto.getTranslations() != null) {
            List<ProductLang> langs = dto.getTranslations().stream().map(t -> {
                ProductLang lang = new ProductLang(product.getId(), t.getLangCode(), t.getName());
                lang.setSubtitle(t.getSubtitle());
                lang.setBrief(t.getBrief());
                lang.setDetail(t.getDetail());
                return lang;
            }).collect(Collectors.toList());
            for (ProductLang lang : langs) {
                langMapper.insert(lang);
            }
        }
        return product.getId();
    }

    // ==================== 2. 修改商品 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UpdateProductDTO dto) {
        // 2.1 检查商品存在
        ProductMP product = productMapper.selectById(id);
        if (product == null) throw new RuntimeException("商品不存在: " + id);

        // 2.2 更新主表非空字段
        if (dto.getCategory() != null) product.setCategory(dto.getCategory());
        if (dto.getBrand() != null) product.setBrand(dto.getBrand());
        if (dto.getModel() != null) product.setModel(dto.getModel());
        if (dto.getPrice() != null) product.setPrice(dto.getPrice());
        if (dto.getOriginalPrice() != null) product.setOriginalPrice(dto.getOriginalPrice());
        if (dto.getStockQuantity() != null) {
            product.setStockQuantity(dto.getStockQuantity());
            product.setInStock(dto.getStockQuantity() > 0);
        }
        if (dto.getInStock() != null) product.setInStock(dto.getInStock());
        if (dto.getImageUrl() != null) product.setImageUrl(dto.getImageUrl());
        if (dto.getMainImages() != null) product.setMainImages(dto.getMainImages());
        if (dto.getTargetAudience() != null) product.setTargetAudience(dto.getTargetAudience());
        if (dto.getFeatured() != null) product.setFeatured(dto.getFeatured());
        if (dto.getSortOrder() != null) product.setSortOrder(dto.getSortOrder());
        if (dto.getStatus() != null) product.setStatus(dto.getStatus());
        productMapper.updateById(product);

        // 2.3 单独更新指定语种翻译 — 不影响其他语种
        if (dto.getTranslations() != null && !dto.getTranslations().isEmpty()) {
            for (UpdateProductDTO.LangItem t : dto.getTranslations()) {
                // 查是否存在该语种翻译
                LambdaQueryWrapper<ProductLang> qw = new LambdaQueryWrapper<>();
                qw.eq(ProductLang::getProductId, id)
                  .eq(ProductLang::getLangCode, t.getLangCode());
                ProductLang existing = langMapper.selectOne(qw);

                if (existing != null) {
                    // 更新已有翻译
                    if (t.getName() != null) existing.setName(t.getName());
                    if (t.getSubtitle() != null) existing.setSubtitle(t.getSubtitle());
                    if (t.getBrief() != null) existing.setBrief(t.getBrief());
                    if (t.getDetail() != null) existing.setDetail(t.getDetail());
                    langMapper.updateById(existing);
                } else {
                    // 新增翻译
                    ProductLang lang = new ProductLang(id, t.getLangCode(),
                            t.getName() != null ? t.getName() : "");
                    lang.setSubtitle(t.getSubtitle());
                    lang.setBrief(t.getBrief());
                    lang.setDetail(t.getDetail());
                    langMapper.insert(lang);
                }
            }
        }
    }

    // ==================== 3. 删除商品 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        productMapper.deleteById(id);               // 主表
        langMapper.deleteByProductId(id);           // 级联删除附表
    }

    // ==================== 4. 分页列表 ====================

    @Override
    public Page<ProductListVO> page(ProductPageQuery query) {
        // [替换] 归一化全码: DB 存储 "zh_CN"，短码 "zh" 无法匹配
        String lang = LanguageContext.getNormalized();

        Page<ProductMP> page = new Page<>(query.getPage(), query.getSize());
        IPage<ProductMP> result = productMapper.selectPageWithLang(page, query, lang);

        // 实体 → VO
        Page<ProductListVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ProductListVO> vos = result.getRecords().stream().map(p -> {
            ProductListVO vo = new ProductListVO();
            BeanUtils.copyProperties(p, vo);
            vo.setBrief(p.getBriefDescription());   // XML 中 brief → briefDescription
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(vos);
        return voPage;
    }

    // ==================== 5. 单条详情 ====================

    @Override
    public ProductDetailVO detail(Long id) {
        // [替换] 归一化语种 + 枚举引用默认值
        String lang = LanguageContext.getNormalized();
        String defaultLang = LanguageEnum.getDefault().getCode();

        // 5.1 查主表
        ProductMP product = productMapper.selectById(id);
        if (product == null) return null;

        // 5.2 查附表 — 目标语种 + 降级语种
        List<ProductLang> langs = langMapper.selectByProductIdsAndLangs(
                List.of(id), List.of(lang, defaultLang));

        // 5.3 降级选择
        ProductLang best = langs.stream()
                .filter(l -> lang.equals(l.getLangCode())).findFirst()
                .orElse(langs.stream().filter(l -> defaultLang.equals(l.getLangCode())).findFirst()
                .orElse(langs.isEmpty() ? null : langs.get(0)));

        // 5.4 组装 VO
        ProductDetailVO vo = new ProductDetailVO();
        BeanUtils.copyProperties(product, vo);
        if (best != null) {
            vo.setName(best.getName());
            vo.setSubtitle(best.getSubtitle());
            vo.setBrief(best.getBrief());
            vo.setDetail(best.getDetail());
            vo.setLangCode(best.getLangCode());
        }
        return vo;
    }
}
