package com.instrument.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.instrument.mp.entity.CategoryI18n;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CategoryI18nMapper extends BaseMapper<CategoryI18n> {

    List<CategoryI18n> selectByCategoryIdsAndLangs(@Param("categoryIds") List<Long> categoryIds,
                                                    @Param("langs") List<String> langs);

    int deleteByCategoryId(@Param("categoryId") Long categoryId);
}
