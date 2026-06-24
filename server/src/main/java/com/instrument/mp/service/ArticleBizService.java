package com.instrument.mp.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.mp.dto.ArticlePageQuery;
import com.instrument.mp.dto.CreateArticleDTO;
import com.instrument.mp.dto.UpdateArticleDTO;
import com.instrument.mp.vo.ArticleAllLangsVO;
import com.instrument.mp.vo.ArticleDetailVO;
import com.instrument.mp.vo.ArticleListVO;

public interface ArticleBizService {
    Long create(CreateArticleDTO dto);
    void update(Long id, UpdateArticleDTO dto);
    void delete(Long id);
    Page<ArticleListVO> page(ArticlePageQuery query);
    ArticleDetailVO detail(Long id);

    /** 管理端：返回所有语种翻译 */
    ArticleAllLangsVO allLangs(Long id);
}
