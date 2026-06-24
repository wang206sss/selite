package com.instrument.service;

import com.instrument.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NewsService {
    
    // 保存新闻
    News saveNews(News news);
    
    // 根据ID查找新闻
    Optional<News> findById(Long id);
    
    // 根据ID查找已发布的新闻
    Optional<News> findPublishedById(Long id);
    
    // 获取所有已发布的新闻（分页）
    Page<News> getPublishedNews(Pageable pageable);
    
    // 获取所有已发布的新闻（不分页）
    List<News> getAllPublishedNews();
    
    // 获取推荐新闻（不分页）
    List<News> getFeaturedNews();

    // 获取推荐新闻（分页）
    Page<News> getFeaturedNews(Pageable pageable);

    // 获取热门新闻按浏览量（分页）
    Page<News> getPopularNews(Pageable pageable);
    
    // 根据分类获取已发布的新闻
    Page<News> getPublishedNewsByCategory(String category, Pageable pageable);
    
    // 搜索已发布的新闻
    Page<News> searchPublishedNews(String keyword, Pageable pageable);
    
    // 根据标签搜索已发布的新闻
    Page<News> getPublishedNewsByTag(String tag, Pageable pageable);
    
    // 获取指定日期范围内的已发布新闻
    Page<News> getPublishedNewsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // 获取最新新闻（用于首页展示）
    List<News> getLatestNews(int limit);

    // 获取指定分类的最新新闻
    List<News> getLatestNewsByCategory(String category, int limit);
    
    // 获取热门新闻
    List<News> getPopularNews(int limit);
    
    // 增加浏览次数
    void incrementViewCount(Long newsId);
    
    // 发布新闻
    void publishNews(Long newsId);
    
    // 取消发布新闻
    void unpublishNews(Long newsId);
    
    // 设置推荐状态
    void setFeatured(Long newsId, boolean featured);
    
    // 删除新闻
    void deleteNews(Long newsId);
    
    // 获取所有新闻（包括未发布的），用于后台管理
    Page<News> getAllNews(Pageable pageable);
    
    // 根据发布状态获取新闻
    Page<News> getNewsByPublishedStatus(boolean published, Pageable pageable);
    
    // 统计已发布新闻数量
    long getPublishedNewsCount();
    
    // 统计总新闻数量（包括未发布的）
    long getTotalNewsCount();
    
    // 统计指定分类的已发布新闻数量
    long getPublishedNewsCountByCategory(String category);
    
    // 获取所有新闻分类
    List<String> getAllCategories();

    // 获取所有已发布新闻的分类（从news表直接查）
    List<String> getPublishedCategories();

    // 获取每个分类的最新一篇新闻
    List<News> getLatestOnePerCategory();
}