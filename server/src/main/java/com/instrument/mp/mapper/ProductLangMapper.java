package com.instrument.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.instrument.mp.entity.ProductLang;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ProductLangMapper extends BaseMapper<ProductLang> {

    /** 批量查指定商品的指定语种翻译 */
    List<ProductLang> selectByProductIdsAndLangs(
            @Param("productIds") List<Long> productIds,
            @Param("langs") List<String> langs);

    /** 按商品ID删除所有翻译 */
    int deleteByProductId(@Param("productId") Long productId);
}
