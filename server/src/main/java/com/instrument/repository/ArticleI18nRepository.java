package com.instrument.repository;

import com.instrument.entity.ArticleI18n;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ArticleI18nRepository extends JpaRepository<ArticleI18n, Long> {

    Optional<ArticleI18n> findByArticleIdAndLangCode(Long articleId, String langCode);

    List<ArticleI18n> findByArticleIdInAndLangCodeIn(List<Long> articleIds, List<String> langCodes);

    List<ArticleI18n> findByArticleId(Long articleId);

    void deleteByArticleId(Long articleId);
}
