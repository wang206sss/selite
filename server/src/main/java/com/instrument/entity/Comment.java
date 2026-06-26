package com.instrument.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 默认构造函数
    public Comment() {
    }

    @NotBlank(message = "评论内容不能为空")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @NotBlank(message = "评论作者不能为空")
    @Size(max = 50, message = "作者名称长度不能超过50个字符")
    @Column(nullable = false)
    private String author;

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    // 用户类型：guest(游客), registered(注册用户)
    @Column(name = "user_type", length = 20)
    private String userType = "guest";

    // 评分（1-5星，适用于产品评论）
    private Integer rating;

    // 评论状态：PENDING(待审核), PUBLISHED(已发布), REJECTED(已拒绝)
    @Column(nullable = false)
    private String status = "PENDING";

    @Column(nullable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // 目标类型：product(产品), news(新闻)
    @NotBlank(message = "目标类型不能为空")
    @Column(nullable = false)
    private String targetType;

    // 目标ID
    @Column(nullable = false)
    private Long targetId;

    // 父评论ID（用于回复功能，0表示顶级评论）
    private Long parentId = 0L;

    // 点赞数
    private int likeCount = 0;

    // 获取和设置方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
