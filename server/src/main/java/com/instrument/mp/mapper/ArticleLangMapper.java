package com.instrument.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.instrument.mp.entity.ArticleLang;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ArticleLangMapper extends BaseMapper<ArticleLang> {

    List<ArticleLang> selectByArticleIdsAndLangs(@Param("articleIds") List<Long> articleIds,
                                                  @Param("langs") List<String> langs);

    int deleteByArticleId(@Param("articleId") Long articleId);
}
