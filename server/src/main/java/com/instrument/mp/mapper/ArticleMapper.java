package com.instrument.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.mp.dto.ArticlePageQuery;
import com.instrument.mp.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /**
     * 分页查主表 — 翻译在Service层批量填充
     * 关键词搜索通过子查询 article_i18n 去重
     */
    IPage<Article> selectPageWithLang(Page<Article> page,
                                       @Param("query") ArticlePageQuery query);
}
