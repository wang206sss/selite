package com.instrument.service;

import com.instrument.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {
    
    // 基础CRUD操作
    User createUser(User user);
    User updateUser(User user);
    void deleteUser(Long id);
    Optional<User> getUserById(Long id);
    Optional<User> getUserByUsername(String username);
    Optional<User> getUserByEmail(String email);
    
    // 分页查询
    Page<User> getAllUsers(Pageable pageable);
    Page<User> getUsersByRole(String role, Pageable pageable);
    Page<User> getUsersByVipStatus(Boolean isVip, Pageable pageable);
    Page<User> getUsersByActiveStatus(Boolean isActive, Pageable pageable);
    Page<User> getUsersByVipLevel(Integer vipLevel, Pageable pageable);
    Page<User> getUsersByMinSpent(Double amount, Pageable pageable);
    Page<User> getUsersByMinPoints(Integer points, Pageable pageable);
    
    // 搜索功能
    Page<User> searchUsers(String keyword, Pageable pageable);
    
    // 用户状态管理
    void activateUser(Long id);
    void deactivateUser(Long id);
    void toggleUserStatus(Long id);
    
    // 密码管理
    void changePassword(Long userId, String newPassword);
    void resetPassword(Long userId);
    
    // VIP管理
    void upgradeToVip(Long userId, Integer vipLevel);
    void downgradeFromVip(Long userId);
    void updateVipLevel(Long userId, Integer vipLevel);
    
    // 积分管理
    void addPoints(Long userId, Integer points);
    void deductPoints(Long userId, Integer points);
    void setPoints(Long userId, Integer points);
    
    // 消费统计
    void updateTotalSpent(Long userId, Double amount);
    void addToTotalSpent(Long userId, Double amount);
    
    // 统计信息
    long getTotalUserCount();
    long getActiveUserCount();
    long getVipUserCount();
    long getUserCountByRole(String role);
    Double getTotalRevenue();
    Double getAverageSpent();
    
    // 批量操作
    void activateUsers(List<Long> userIds);
    void deactivateUsers(List<Long> userIds);
    void deleteUsers(List<Long> userIds);
    void upgradeUsersToVip(List<Long> userIds, Integer vipLevel);
    
    // 验证方法
    boolean isUsernameAvailable(String username);
    boolean isEmailAvailable(String email);
    boolean isValidPassword(String password);
} 