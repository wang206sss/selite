package com.instrument.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.mp.dto.ProductPageQuery;
import com.instrument.mp.entity.ProductMP;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品主表 Mapper — 继承 BaseMapper 获得 CRUD，联表查在 XML
 */
@Mapper
public interface ProductMPMapper extends BaseMapper<ProductMP> {

    /** 分页联表查询 — 当前语种翻译，降级 zh_CN */
    IPage<com.instrument.mp.entity.ProductMP> selectPageWithLang(
            Page<ProductMP> page,
            @Param("query") ProductPageQuery query,
            @Param("lang") String lang);

    /** 单条联表查询 — 含当前语种翻译内容 */
    com.instrument.mp.entity.ProductMP selectByIdWithLang(
            @Param("id") Long id,
            @Param("lang") String lang);
}
