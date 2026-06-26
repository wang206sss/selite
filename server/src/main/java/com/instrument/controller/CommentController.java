package com.instrument.controller;

import com.instrument.entity.Comment;
import com.instrument.entity.Product;
import com.instrument.repository.ProductRepository;
import com.instrument.service.CommentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rollins-waimao/comments")
public class CommentController {

    private final CommentService commentService;
    private final ProductRepository productRepository;

    public CommentController(CommentService commentService, ProductRepository productRepository) {
        this.commentService = commentService;
        this.productRepository = productRepository;
    }

    // 产品评论管理页面（仅显示产品评论）
    private static final String COMMENT_TARGET_TYPE = "product";

    @GetMapping
    public String commentList(Model model,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "ALL") String status,
                              @RequestParam(required = false) String keyword) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Comment> commentsPage;

        // 始终只查询产品评论
        if (keyword != null && !keyword.isEmpty()) {
            commentsPage = commentService.searchCommentsByTargetType(COMMENT_TARGET_TYPE, keyword, pageable);
        } else if (!"ALL".equals(status)) {
            commentsPage = commentService.getCommentsByTargetTypeAndStatus(COMMENT_TARGET_TYPE, status, pageable);
        } else {
            commentsPage = commentService.getCommentsByTargetType(COMMENT_TARGET_TYPE, pageable);
        }

        model.addAttribute("comments", commentsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", commentsPage.getTotalPages());
        model.addAttribute("totalComments", commentsPage.getTotalElements());
        model.addAttribute("statusFilter", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activePage", "comments");
        model.addAttribute("commentCounts", commentService.getCommentCountByStatusAndTargetType(COMMENT_TARGET_TYPE));

        // 为每条产品评论查询对应的产品名称
        Map<Long, String> productNameMap = new HashMap<>();
        for (Comment c : commentsPage.getContent()) {
            if (c.getTargetId() != null) {
                productRepository.findById(c.getTargetId()).ifPresent(p -> {
                    String name = (p.getName() != null) ? p.getName() : (p.getModel() != null ? p.getModel() : "");
                    if (!name.isEmpty()) productNameMap.put(c.getId(), name);
                });
            }
        }
        model.addAttribute("productNames", productNameMap);

        return "admin/comments";
    }

    // 评论详情页面
    @GetMapping("/view/{id}")
    public String commentDetail(@PathVariable Long id, Model model) {
        Comment comment = commentService.getCommentById(id);

        if (comment != null) {
            model.addAttribute("comment", comment);
            model.addAttribute("replies", commentService.getRepliesByCommentId(id, "PUBLISHED"));
            return "admin/comment-detail";
        } else {
            return "404";
        }
    }

    // 更新评论状态
    @PostMapping("/update-status/{id}")
    public String updateCommentStatus(@PathVariable Long id,
                                      @RequestParam String status,
                                      RedirectAttributes redirectAttributes) {
        Comment updatedComment = commentService.updateCommentStatus(id, status);
        if (updatedComment != null) {
            redirectAttributes.addFlashAttribute("successMessage", "评论状态更新成功！");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "评论状态更新失败！");
        }
        return "redirect:/rollins-waimao/comments";
    }

    // 批量更新评论状态
    @PostMapping("/batch-update-status")
    public String batchUpdateStatus(@RequestParam List<Long> commentIds,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        try {
            commentService.updateCommentsStatus(commentIds, status);
            redirectAttributes.addFlashAttribute("successMessage", "批量更新评论状态成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "批量更新评论状态失败！");
        }
        return "redirect:/rollins-waimao/comments";
    }

    // 删除评论
    @PostMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            commentService.deleteComment(id);
            redirectAttributes.addFlashAttribute("successMessage", "评论删除成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "评论删除失败！");
        }
        return "redirect:/rollins-waimao/comments";
    }

    // 批量删除评论
    @PostMapping("/batch-delete")
    public String batchDeleteComments(@RequestParam List<Long> commentIds,
                                      RedirectAttributes redirectAttributes) {
        try {
            commentService.deleteComments(commentIds);
            redirectAttributes.addFlashAttribute("successMessage", "批量删除评论成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "批量删除评论失败！");
        }
        return "redirect:/rollins-waimao/comments";
    }

    // API - 获取评论列表
    @GetMapping("/api/comments")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) Long targetId,
            @RequestParam(defaultValue = "ALL") String status) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Comment> commentsPage;

        if (targetType != null && targetId != null) {
            if ("ALL".equals(status)) {
                commentsPage = commentService.getCommentsByTarget(targetType, targetId, pageable);
            } else {
                commentsPage = commentService.getCommentsByTargetAndStatus(targetType, targetId, status, pageable);
            }
        } else if ("ALL".equals(status)) {
            commentsPage = commentService.getAllComments(pageable);
        } else {
            commentsPage = commentService.getCommentsByStatus(status, pageable);
        }

        Map<String, Object> response = new HashMap<>();

        List<Map<String, Object>> enrichedComments = new java.util.ArrayList<>();
        for (Comment c : commentsPage.getContent()) {
            Map<String, Object> enriched = new HashMap<>();
            enriched.put("id", c.getId());
            enriched.put("author", c.getAuthor());
            enriched.put("content", c.getContent());
            enriched.put("rating", c.getRating());
            enriched.put("status", c.getStatus());
            enriched.put("userType", c.getUserType());
            enriched.put("targetType", c.getTargetType());
            enriched.put("targetId", c.getTargetId());
            enriched.put("createTime", c.getCreateTime());
            if ("product".equals(c.getTargetType()) && c.getTargetId() != null) {
                productRepository.findById(c.getTargetId()).ifPresent(p -> {
                    enriched.put("targetModel", p.getModel() != null ? p.getModel() : "");
                    enriched.put("targetName", p.getName() != null ? p.getName() : "");
                });
            }
            if (!enriched.containsKey("targetModel")) {
                enriched.put("targetModel", "");
                enriched.put("targetName", "");
            }
            enrichedComments.add(enriched);
        }

        response.put("comments", enrichedComments);
        response.put("currentPage", commentsPage.getNumber());
        response.put("totalItems", commentsPage.getTotalElements());
        response.put("totalPages", commentsPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    // API - 获取顶级评论
    @GetMapping("/api/comments/top-level")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTopLevelComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String targetType,
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "PUBLISHED") String status) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Comment> commentsPage = commentService.getTopLevelComments(targetType, targetId, status, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("comments", commentsPage.getContent());
        response.put("currentPage", commentsPage.getNumber());
        response.put("totalItems", commentsPage.getTotalElements());
        response.put("totalPages", commentsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    // API - 获取评论回复
    @GetMapping("/api/comments/{id}/replies")
    @ResponseBody
    public ResponseEntity<List<Comment>> getReplies(@PathVariable Long id,
                                                   @RequestParam(defaultValue = "PUBLISHED") String status) {
        
        List<Comment> replies = commentService.getRepliesByCommentId(id, status);
        return ResponseEntity.ok(replies);
    }

    // API - 创建评论
    @PostMapping("/api/comments")
    @ResponseBody
    public ResponseEntity<Comment> createComment(@RequestBody Comment comment) {
        try {
            comment.setStatus("PENDING"); // 新评论默认待审核
            Comment savedComment = commentService.saveComment(comment);
            return ResponseEntity.ok(savedComment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // API - 更新评论
    @PutMapping("/api/comments/{id}")
    @ResponseBody
    public ResponseEntity<Comment> updateComment(@PathVariable Long id, @RequestBody Comment commentDetails) {
        Comment comment = commentService.getCommentById(id);
        if (comment == null) {
            return ResponseEntity.notFound().build();
        }
        
        comment.setContent(commentDetails.getContent());
        comment.setAuthor(commentDetails.getAuthor());
        comment.setEmail(commentDetails.getEmail());
        comment.setStatus(commentDetails.getStatus());
        
        Comment updatedComment = commentService.saveComment(comment);
        return ResponseEntity.ok(updatedComment);
    }

    // API - 删除评论
    @DeleteMapping("/api/comments/{id}")
    @ResponseBody
    public ResponseEntity<Void> deleteCommentApi(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // API - 更新评论状态
    @PatchMapping("/api/comments/{id}/status")
    @ResponseBody
    public ResponseEntity<Comment> updateCommentStatusApi(@PathVariable Long id, @RequestParam String status) {
        Comment updatedComment = commentService.updateCommentStatus(id, status);
        if (updatedComment != null) {
            return ResponseEntity.ok(updatedComment);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
