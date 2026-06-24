package com.instrument.service.impl;

import com.instrument.entity.Category;
import com.instrument.entity.News;
import com.instrument.repository.NewsRepository;
import com.instrument.service.CategoryService;
import com.instrument.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private CategoryService categoryService;

    @Override
    public News saveNews(News news) {
        if (news.getId() == null) {
            news.setPublishDate(LocalDateTime.now());
        }
        news.setUpdateDate(LocalDateTime.now());
        return newsRepository.save(news);
    }

    @Override
    public Optional<News> findById(Long id) {
        return newsRepository.findById(id);
    }

    @Override
    public Optional<News> findPublishedById(Long id) {
        News news = newsRepository.findByIdAndPublishedTrue(id);
        return Optional.ofNullable(news);
    }

    @Override
    public Page<News> getPublishedNews(Pageable pageable) {
        return newsRepository.findByPublishedTrueOrderByPublishDateDesc(pageable);
    }

    @Override
    public List<News> getAllPublishedNews() {
        return newsRepository.findByPublishedTrueOrderByPublishDateDesc();
    }

    @Override
    public List<News> getFeaturedNews() {
        return newsRepository.findByPublishedTrueAndFeaturedTrueOrderByPublishDateDesc();
    }

    @Override
    public Page<News> getFeaturedNews(Pageable pageable) {
        return newsRepository.findByPublishedTrueAndFeaturedTrueOrderByPublishDateDesc(pageable);
    }

    @Override
    public Page<News> getPopularNews(Pageable pageable) {
        return newsRepository.findByPublishedTrueOrderByViewCountDesc(pageable);
    }

    @Override
    public Page<News> getPublishedNewsByCategory(String category, Pageable pageable) {
        return newsRepository.findByPublishedTrueAndCategoryOrderByPublishDateDesc(category, pageable);
    }

    @Override
    public Page<News> searchPublishedNews(String keyword, Pageable pageable) {
        return newsRepository.searchPublishedNews(keyword, pageable);
    }

    @Override
    public Page<News> getPublishedNewsByTag(String tag, Pageable pageable) {
        return newsRepository.findByPublishedTrueAndTagsContaining(tag, pageable);
    }

    @Override
    public Page<News> getPublishedNewsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return newsRepository.findByPublishedTrueAndPublishDateBetweenOrderByPublishDateDesc(startDate, endDate, pageable);
    }

    @Override
    public List<News> getLatestNews(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return newsRepository.findByPublishedTrueOrderByPublishDateDesc(pageable).getContent();
    }

    @Override
    public List<News> getLatestNewsByCategory(String category, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return newsRepository.findByPublishedTrueAndCategoryOrderByPublishDateDesc(category, pageable).getContent();
    }

    @Override
    public List<News> getPopularNews(int limit) {
        return newsRepository.findTop5ByPublishedTrueOrderByViewCountDesc();
    }

    @Override
    @Transactional
    public void incrementViewCount(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setViewCount(news.getViewCount() + 1);
            newsRepository.save(news);
        }
    }

    @Override
    @Transactional
    public void publishNews(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setPublished(true);
            news.setPublishDate(LocalDateTime.now());
            newsRepository.save(news);
        }
    }

    @Override
    @Transactional
    public void unpublishNews(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setPublished(false);
            newsRepository.save(news);
        }
    }

    @Override
    @Transactional
    public void setFeatured(Long newsId, boolean featured) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setFeatured(featured);
            newsRepository.save(news);
        }
    }

    @Override
    public void deleteNews(Long newsId) {
        newsRepository.deleteById(newsId);
    }

    @Override
    public Page<News> getAllNews(Pageable pageable) {
        return newsRepository.findAllByOrderByPublishDateDesc(pageable);
    }

    @Override
    public Page<News> getNewsByPublishedStatus(boolean published, Pageable pageable) {
        return newsRepository.findByPublishedOrderByPublishDateDesc(published, pageable);
    }

    @Override
    public long getPublishedNewsCount() {
        return newsRepository.countByPublishedTrue();
    }

    @Override
    public long getPublishedNewsCountByCategory(String category) {
        return newsRepository.countByPublishedTrueAndCategory(category);
    }

    @Override
    public long getTotalNewsCount() {
        return newsRepository.count();
    }

    @Override
    public List<String> getAllCategories() {
        return categoryService.getCategoriesByType(Category.CategoryType.NEWS_CATEGORY);
    }

    @Override
    public List<String> getPublishedCategories() {
        return newsRepository.findDistinctCategoriesByPublishedTrue();
    }

    @Override
    public List<News> getLatestOnePerCategory() {
        List<String> categories = getPublishedCategories();
        if (categories.isEmpty()) {
            // 降级：使用分类管理表中的分类
            categories = getAllCategories();
        }
        List<News> result = new java.util.ArrayList<>();
        for (String cat : categories) {
            News latest = newsRepository.findFirstByPublishedTrueAndCategoryOrderByPublishDateDesc(cat);
            if (latest != null) {
                result.add(latest);
            }
        }
        // 按发布时间倒序
        result.sort((a, b) -> b.getPublishDate().compareTo(a.getPublishDate()));
        return result;
    }
}