package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.entity.Comment;
import com.instrument.entity.News;
import com.instrument.service.CategoryService;
import com.instrument.service.CommentService;
import com.instrument.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rollins-waimao/news-management")
public class NewsManagementController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private CategoryService categoryService;

    // 调试端点 - 测试模板渲染
    @GetMapping("/debug/news-management")
    public String debugNewsManagement(Model model) {
        try {
            Pageable newsPageable = PageRequest.of(0, 10);
            Page<News> newsPage = newsService.getAllNews(newsPageable);
            model.addAttribute("newsList", newsPage.getContent());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", newsPage.getTotalPages());
            model.addAttribute("totalElements", newsPage.getTotalElements());
            model.addAttribute("publishedCount", newsService.getPublishedNewsCount());
            model.addAttribute("draftCount", newsService.getTotalNewsCount() - newsService.getPublishedNewsCount());
            model.addAttribute("publishedCommentCount", 0L);
            model.addAttribute("pendingCommentCount", 0L);
            model.addAttribute("rejectedCommentCount", 0L);
            model.addAttribute("newsCategories", categoryService.getCategoriesByType(Category.CategoryType.NEWS_CATEGORY));
            model.addAttribute("comments", commentService.getCommentsByTargetType("news", PageRequest.of(0, 20)).getContent());
            model.addAttribute("popularNews", newsService.getPopularNews(PageRequest.of(0, 10)).getContent());
            model.addAttribute("popularCurrentPage", 0);
            model.addAttribute("popularTotalPages", newsService.getPopularNews(PageRequest.of(0, 10)).getTotalPages());
            model.addAttribute("popularTotalElements", newsService.getPopularNews(PageRequest.of(0, 10)).getTotalElements());
            model.addAttribute("featuredNewsList", newsService.getFeaturedNews(PageRequest.of(0, 10)).getContent());
            model.addAttribute("featuredCurrentPage", 0);
            model.addAttribute("featuredTotalPages", newsService.getFeaturedNews(PageRequest.of(0, 10)).getTotalPages());
            model.addAttribute("featuredTotalElements", newsService.getFeaturedNews(PageRequest.of(0, 10)).getTotalElements());
            model.addAttribute("activePage", "news");
            return "admin/news-management";
        } catch (Exception e) {
            model.addAttribute("errorMsg", e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            return "error";
        }
    }

    // 统一管理页面
    @GetMapping
    public String newsManagement(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) Boolean published,
                                  @RequestParam(required = false) String commentStatus,
                                  @RequestParam(defaultValue = "0") int commentPage,
                                  @RequestParam(defaultValue = "0") int featuredPage,
                                  @RequestParam(defaultValue = "0") int popularPage,
                                  Model model) {
        // 文章管理数据
        Pageable newsPageable = PageRequest.of(page, size);
        Page<News> newsPage;
        if (published != null) {
            newsPage = newsService.getNewsByPublishedStatus(published, newsPageable);
        } else {
            newsPage = newsService.getAllNews(newsPageable);
        }
        model.addAttribute("newsList", newsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", newsPage.getTotalPages());
        model.addAttribute("totalElements", newsPage.getTotalElements());
        model.addAttribute("published", published);

        // 评论管理数据（仅显示新闻评论）
        Pageable commentPageable = PageRequest.of(commentPage, 20);
        Page<Comment> commentsPage;
        if (commentStatus != null && !commentStatus.isEmpty()) {
            commentsPage = commentService.getCommentsByTargetTypeAndStatus("news", commentStatus, commentPageable);
        } else {
            commentsPage = commentService.getCommentsByTargetType("news", commentPageable);
        }
        model.addAttribute("comments", commentsPage.getContent());
        model.addAttribute("commentCurrentPage", commentPage);
        model.addAttribute("commentTotalPages", commentsPage.getTotalPages());
        model.addAttribute("commentStatus", commentStatus);

        // 评论统计（仅统计新闻评论）
        Map<String, Long> commentStats = commentService.getCommentCountByStatusAndTargetType("news");
        model.addAttribute("pendingCommentCount", commentStats.getOrDefault("PENDING", 0L));
        model.addAttribute("publishedCommentCount", commentStats.getOrDefault("PUBLISHED", 0L));
        model.addAttribute("rejectedCommentCount", commentStats.getOrDefault("REJECTED", 0L));

        // 分类管理数据（含描述）
        List<String> categories = categoryService.getCategoriesByType(Category.CategoryType.NEWS_CATEGORY);
        model.addAttribute("newsCategories", categories);
        model.addAttribute("newsCategoryEntities", categoryService.getCategoryEntitiesByType(Category.CategoryType.NEWS_CATEGORY));

        // 热门新闻（按浏览量排序 - 分页）
        Pageable popularPageable = PageRequest.of(popularPage, 10);
        Page<News> popularNewsPage = newsService.getPopularNews(popularPageable);
        model.addAttribute("popularNews", popularNewsPage.getContent());
        model.addAttribute("popularCurrentPage", popularPage);
        model.addAttribute("popularTotalPages", popularNewsPage.getTotalPages());
        model.addAttribute("popularTotalElements", popularNewsPage.getTotalElements());

        // 推荐新闻（分页）
        Pageable featuredPageable = PageRequest.of(featuredPage, 10);
        Page<News> featuredNewsPage = newsService.getFeaturedNews(featuredPageable);
        model.addAttribute("featuredNewsList", featuredNewsPage.getContent());
        model.addAttribute("featuredCurrentPage", featuredPage);
        model.addAttribute("featuredTotalPages", featuredNewsPage.getTotalPages());
        model.addAttribute("featuredTotalElements", featuredNewsPage.getTotalElements());

        // 统计数据
        model.addAttribute("publishedCount", newsService.getPublishedNewsCount());
        model.addAttribute("draftCount", newsService.getTotalNewsCount() - newsService.getPublishedNewsCount());
        model.addAttribute("totalNewsCount", newsService.getTotalNewsCount());

        model.addAttribute("activePage", "news");
        return "admin/news-management";
    }

    // 添加新闻分类
    @PostMapping("/categories/add")
    @ResponseBody
    public Map<String, Object> addCategory(@RequestParam String name,
                                           @RequestParam(defaultValue = "") String description,
                                           @RequestParam(required = false) String code) {
        try {
            categoryService.addCategory(name, description, code, Category.CategoryType.NEWS_CATEGORY);
            return Map.of("success", true, "message", "分类添加成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", "添加失败: " + e.getMessage());
        }
    }

    // 删除新闻分类
    @PostMapping("/categories/delete")
    @ResponseBody
    public Map<String, Object> deleteCategory(@RequestParam String name) {
        try {
            categoryService.deleteCategory(name, Category.CategoryType.NEWS_CATEGORY);
            return Map.of("success", true, "message", "分类删除成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", "删除失败: " + e.getMessage());
        }
    }

    // 更新新闻分类
    @PostMapping("/categories/update")
    @ResponseBody
    public Map<String, Object> updateCategory(@RequestParam String oldName,
                                               @RequestParam String newName,
                                               @RequestParam(defaultValue = "") String description,
                                               @RequestParam(required = false) String code) {
        try {
            categoryService.updateCategory(oldName, newName, description, code, Category.CategoryType.NEWS_CATEGORY);
            return Map.of("success", true, "message", "分类更新成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", "更新失败: " + e.getMessage());
        }
    }

    // 审核评论
    @PostMapping("/comments/approve/{id}")
    @ResponseBody
    public Map<String, Object> approveComment(@PathVariable Long id) {
        try {
            commentService.updateCommentStatus(id, "PUBLISHED");
            return Map.of("success", true, "message", "评论已审核通过");
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败: " + e.getMessage());
        }
    }

    // 拒绝评论
    @PostMapping("/comments/reject/{id}")
    @ResponseBody
    public Map<String, Object> rejectComment(@PathVariable Long id) {
        try {
            commentService.updateCommentStatus(id, "REJECTED");
            return Map.of("success", true, "message", "评论已拒绝");
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败: " + e.getMessage());
        }
    }

    // 批量更新评论状态
    @PostMapping("/comments/batch-update")
    @ResponseBody
    public Map<String, Object> batchUpdateComments(@RequestParam List<Long> ids, @RequestParam String status) {
        try {
            commentService.updateCommentsStatus(ids, status);
            return Map.of("success", true, "message", "批量操作成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败: " + e.getMessage());
        }
    }

    // 批量删除评论
    @PostMapping("/comments/batch-delete")
    @ResponseBody
    public Map<String, Object> batchDeleteComments(@RequestParam List<Long> ids) {
        try {
            commentService.deleteComments(ids);
            return Map.of("success", true, "message", "批量删除成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", "删除失败: " + e.getMessage());
        }
    }

    // 设置热门推荐
    @PostMapping("/news/{id}/featured")
    @ResponseBody
    public Map<String, Object> setFeatured(@PathVariable Long id, @RequestParam boolean featured) {
        try {
            newsService.setFeatured(id, featured);
            return Map.of("success", true, "message", featured ? "已设为推荐" : "已取消推荐");
        } catch (Exception e) {
            return Map.of("success", false, "message", "操作失败: " + e.getMessage());
        }
    }
}
