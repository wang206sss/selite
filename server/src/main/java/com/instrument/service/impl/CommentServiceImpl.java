package com.instrument.service.impl;

import com.instrument.entity.Comment;
import com.instrument.repository.CommentRepository;
import com.instrument.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Override
    public Comment saveComment(Comment comment) {
        return commentRepository.save(comment);
    }

    @Override
    public Page<Comment> getAllComments(Pageable pageable) {
        return commentRepository.findAllByOrderByCreateTimeDesc(pageable);
    }

    @Override
    public Comment getCommentById(Long id) {
        return commentRepository.findById(id).orElse(null);
    }

    @Override
    public Comment updateComment(Comment comment) {
        return commentRepository.save(comment);
    }

    @Override
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }

    @Override
    public void deleteComments(List<Long> ids) {
        commentRepository.deleteAllById(ids);
    }

    @Override
    public Comment updateCommentStatus(Long id, String status) {
        Comment comment = getCommentById(id);
        if (comment != null) {
            comment.setStatus(status);
            return commentRepository.save(comment);
        }
        return null;
    }

    @Override
    public void updateCommentsStatus(List<Long> ids, String status) {
        List<Comment> comments = commentRepository.findAllById(ids);
        comments.forEach(comment -> comment.setStatus(status));
        commentRepository.saveAll(comments);
    }

    @Override
    public Page<Comment> getCommentsByTarget(String targetType, Long targetId, Pageable pageable) {
        return getCommentsByTargetAndStatus(targetType, targetId, "PUBLISHED", pageable);
    }

    @Override
    public Page<Comment> getCommentsByTargetAndStatus(String targetType, Long targetId, String status, Pageable pageable) {
        return commentRepository.findByTargetTypeAndTargetIdAndStatusOrderByCreateTimeDesc(
                targetType, targetId, status, pageable);
    }

    @Override
    public Page<Comment> getTopLevelComments(String targetType, Long targetId, String status, Pageable pageable) {
        return commentRepository.findByTargetTypeAndTargetIdAndParentIdAndStatusOrderByCreateTimeDesc(
                targetType, targetId, null, status, pageable);
    }

    @Override
    public List<Comment> getRepliesByCommentId(Long commentId, String status) {
        return commentRepository.findByParentIdAndStatusOrderByCreateTimeAsc(commentId, status);
    }

    @Override
    public Page<Comment> getCommentsByStatus(String status, Pageable pageable) {
        return commentRepository.findByStatusOrderByCreateTimeDesc(status, pageable);
    }

    @Override
    public Page<Comment> searchCommentsByAuthor(String author, Pageable pageable) {
        return commentRepository.findByAuthorContainingIgnoreCaseOrderByCreateTimeDesc(author, pageable);
    }

    @Override
    public Page<Comment> getCommentsByTargetType(String targetType, Pageable pageable) {
        return commentRepository.findByTargetTypeOrderByCreateTimeDesc(targetType, pageable);
    }

    @Override
    public Page<Comment> getCommentsByTargetTypeAndStatus(String targetType, String status, Pageable pageable) {
        return commentRepository.findByTargetTypeAndStatusOrderByCreateTimeDesc(targetType, status, pageable);
    }

    @Override
    public Page<Comment> searchCommentsByTargetType(String targetType, String keyword, Pageable pageable) {
        return commentRepository.searchCommentsByTargetType(targetType, keyword, pageable);
    }

    @Override
    public Page<Comment> searchComments(String keyword, Pageable pageable) {
        return commentRepository.searchComments(keyword, pageable);
    }

    @Override
    public Map<String, Long> getCommentCountByStatus() {
        Map<String, Long> countMap = new HashMap<>();
        countMap.put("ALL", commentRepository.count());
        countMap.put("PUBLISHED", commentRepository.countByStatus("PUBLISHED"));
        countMap.put("PENDING", commentRepository.countByStatus("PENDING"));
        countMap.put("REJECTED", commentRepository.countByStatus("REJECTED"));
        return countMap;
    }

    @Override
    public Map<String, Long> getCommentCountByStatusAndTargetType(String targetType) {
        Map<String, Long> countMap = new HashMap<>();
        countMap.put("ALL", commentRepository.countByTargetTypeAndStatus(targetType, "PUBLISHED")
                + commentRepository.countByTargetTypeAndStatus(targetType, "PENDING")
                + commentRepository.countByTargetTypeAndStatus(targetType, "REJECTED"));
        countMap.put("PUBLISHED", commentRepository.countByTargetTypeAndStatus(targetType, "PUBLISHED"));
        countMap.put("PENDING", commentRepository.countByTargetTypeAndStatus(targetType, "PENDING"));
        countMap.put("REJECTED", commentRepository.countByTargetTypeAndStatus(targetType, "REJECTED"));
        return countMap;
    }

    @Override
    public long getCommentCountByTarget(String targetType, Long targetId, String status) {
        return commentRepository.countByTargetTypeAndTargetIdAndStatus(targetType, targetId, status);
    }

    @Override
    public long getTotalCommentCount() {
        return commentRepository.count();
    }
}
