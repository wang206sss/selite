package com.instrument.service;

import com.instrument.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

public interface CommentService {
    // 保存评论
    Comment saveComment(Comment comment);
    
    // 获取评论列表
    Page<Comment> getAllComments(Pageable pageable);
    
    // 根据ID获取评论
    Comment getCommentById(Long id);
    
    // 更新评论
    Comment updateComment(Comment comment);
    
    // 删除评论
    void deleteComment(Long id);
    
    // 批量删除评论
    void deleteComments(List<Long> ids);
    
    // 更新评论状态
    Comment updateCommentStatus(Long id, String status);
    
    // 批量更新评论状态
    void updateCommentsStatus(List<Long> ids, String status);
    
    // 根据目标类型和ID获取评论
    Page<Comment> getCommentsByTarget(String targetType, Long targetId, Pageable pageable);
    
    // 根据目标类型、ID和状态获取评论
    Page<Comment> getCommentsByTargetAndStatus(String targetType, Long targetId, String status, Pageable pageable);
    
    // 获取顶级评论
    Page<Comment> getTopLevelComments(String targetType, Long targetId, String status, Pageable pageable);
    
    // 获取评论的回复
    List<Comment> getRepliesByCommentId(Long commentId, String status);
    
    // 根据状态获取评论
    Page<Comment> getCommentsByStatus(String status, Pageable pageable);
    
    // 根据作者搜索评论
    Page<Comment> searchCommentsByAuthor(String author, Pageable pageable);
    
    // 根据目标类型获取评论
    Page<Comment> getCommentsByTargetType(String targetType, Pageable pageable);

    // 根据目标类型和状态获取评论
    Page<Comment> getCommentsByTargetTypeAndStatus(String targetType, String status, Pageable pageable);

    // 根据目标类型搜索评论
    Page<Comment> searchCommentsByTargetType(String targetType, String keyword, Pageable pageable);

    // 搜索评论
    Page<Comment> searchComments(String keyword, Pageable pageable);

    // 获取不同状态的评论数量
    Map<String, Long> getCommentCountByStatus();

    // 获取指定目标类型不同状态的评论数量
    Map<String, Long> getCommentCountByStatusAndTargetType(String targetType);
    
    // 获取目标的评论数量
    long getCommentCountByTarget(String targetType, Long targetId, String status);
    
    // 获取所有评论数量
    long getTotalCommentCount();
}
