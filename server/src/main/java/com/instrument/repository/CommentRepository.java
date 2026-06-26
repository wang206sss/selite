package com.instrument.repository;

import com.instrument.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    // 按目标类型和目标ID查询评论
    Page<Comment> findByTargetTypeAndTargetIdAndStatusOrderByCreateTimeDesc(
            @Param("targetType") String targetType,
            @Param("targetId") Long targetId,
            @Param("status") String status,
            Pageable pageable);
    
    // 按目标类型和目标ID查询顶级评论
    Page<Comment> findByTargetTypeAndTargetIdAndParentIdAndStatusOrderByCreateTimeDesc(
            @Param("targetType") String targetType,
            @Param("targetId") Long targetId,
            @Param("parentId") Long parentId,
            @Param("status") String status,
            Pageable pageable);
    
    // 按父评论ID查询回复
    List<Comment> findByParentIdAndStatusOrderByCreateTimeAsc(
            @Param("parentId") Long parentId,
            @Param("status") String status);
    
    // 按状态查询所有评论（用于后台管理）
    Page<Comment> findByStatusOrderByCreateTimeDesc(
            @Param("status") String status,
            Pageable pageable);
    
    // 查询所有评论（用于后台管理）
    Page<Comment> findAllByOrderByCreateTimeDesc(Pageable pageable);
    
    // 按作者查询评论
    Page<Comment> findByAuthorContainingIgnoreCaseOrderByCreateTimeDesc(
            @Param("author") String author,
            Pageable pageable);
    
    // 按目标类型查询评论
    Page<Comment> findByTargetTypeOrderByCreateTimeDesc(
            @Param("targetType") String targetType,
            Pageable pageable);

    // 按目标类型和状态查询评论
    Page<Comment> findByTargetTypeAndStatusOrderByCreateTimeDesc(
            @Param("targetType") String targetType,
            @Param("status") String status,
            Pageable pageable);

    // 按目标类型搜索评论（作者、内容、邮箱）
    @Query("SELECT c FROM Comment c WHERE c.targetType = :targetType AND (LOWER(c.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.createTime DESC")
    Page<Comment> searchCommentsByTargetType(@Param("targetType") String targetType, @Param("keyword") String keyword, Pageable pageable);

    // 统计不同状态的评论数量
    long countByStatus(@Param("status") String status);

    // 按目标类型和状态统计评论数量
    long countByTargetTypeAndStatus(@Param("targetType") String targetType, @Param("status") String status);

    // 统计目标的评论数量
    long countByTargetTypeAndTargetIdAndStatus(
            @Param("targetType") String targetType,
            @Param("targetId") Long targetId,
            @Param("status") String status);

    // 搜索评论（按作者、内容、邮箱）
    @Query("SELECT c FROM Comment c WHERE (LOWER(c.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.createTime DESC")
    Page<Comment> searchComments(@Param("keyword") String keyword, Pageable pageable);
}
