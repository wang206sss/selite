package com.instrument.repository;

import com.instrument.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {
    
    // 查找所有已发布的新闻，按发布时间倒序排列
    Page<News> findByPublishedTrueOrderByPublishDateDesc(Pageable pageable);
    
    // 查找所有已发布的新闻，按发布时间倒序排列
    List<News> findByPublishedTrueOrderByPublishDateDesc();
    
    // 查找推荐新闻（不分页）
    List<News> findByPublishedTrueAndFeaturedTrueOrderByPublishDateDesc();

    // 查找推荐新闻（分页）
    Page<News> findByPublishedTrueAndFeaturedTrueOrderByPublishDateDesc(Pageable pageable);

    // 查找热门新闻按浏览量（分页）
    Page<News> findByPublishedTrueOrderByViewCountDesc(Pageable pageable);
    
    // 根据分类查找已发布的新闻
    Page<News> findByPublishedTrueAndCategoryOrderByPublishDateDesc(String category, Pageable pageable);
    
    // 根据标题或内容搜索已发布的新闻
    @Query("SELECT n FROM News n WHERE n.published = true AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY n.publishDate DESC")
    Page<News> searchPublishedNews(@Param("keyword") String keyword, Pageable pageable);
    
    // 按标题原生查询 — List 版本（LIKE 模式在 Java 侧拼接，避免 CONCAT 中文问题）
    @Query(value = "SELECT * FROM news WHERE published = 1 AND title LIKE :pattern ORDER BY publish_date DESC", nativeQuery = true)
    List<News> searchByTitleNative(@Param("pattern") String pattern);

    // 按标题原生查询 — 分页版本
    @Query(value = "SELECT * FROM news WHERE published = 1 AND title LIKE CONCAT('%', :keyword, '%') ORDER BY publish_date DESC",
           countQuery = "SELECT COUNT(*) FROM news WHERE published = 1 AND title LIKE CONCAT('%', :keyword, '%')",
           nativeQuery = true)
    Page<News> searchByTitleNativePaged(@Param("keyword") String keyword, Pageable pageable);

    // 根据标签搜索已发布的新闻
    @Query("SELECT n FROM News n WHERE n.published = true AND LOWER(n.tags) LIKE LOWER(CONCAT('%', :tag, '%')) ORDER BY n.publishDate DESC")
    Page<News> findByPublishedTrueAndTagsContaining(@Param("tag") String tag, Pageable pageable);
    
    // 查找指定日期范围内的已发布新闻
    Page<News> findByPublishedTrueAndPublishDateBetweenOrderByPublishDateDesc(
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // 统计已发布新闻数量
    long countByPublishedTrue();
    
    // 统计指定分类的已发布新闻数量
    long countByPublishedTrueAndCategory(String category);
    
    // 查找最新的新闻（用于首页展示）
    List<News> findTop6ByPublishedTrueOrderByPublishDateDesc();
    
    // 查找热门新闻（按浏览次数排序）
    List<News> findTop5ByPublishedTrueOrderByViewCountDesc();

    // 查找指定分类最新一篇已发布新闻
    News findFirstByPublishedTrueAndCategoryOrderByPublishDateDesc(String category);

    // 查找所有不同的分类
    @Query("SELECT DISTINCT n.category FROM News n WHERE n.published = true AND n.category IS NOT NULL AND n.category <> ''")
    List<String> findDistinctCategoriesByPublishedTrue();
    
    // 根据ID查找已发布的新闻
    News findByIdAndPublishedTrue(Long id);
    
    // 查找所有新闻（包括未发布的），用于后台管理
    Page<News> findAllByOrderByPublishDateDesc(Pageable pageable);
    
    // 根据发布状态查找新闻
    Page<News> findByPublishedOrderByPublishDateDesc(boolean published, Pageable pageable);
} 