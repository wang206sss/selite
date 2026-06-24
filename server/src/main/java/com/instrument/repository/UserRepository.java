package com.instrument.repository;

import com.instrument.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    
    // 按角色查询
    List<User> findByRole(String role);
    Page<User> findByRole(String role, Pageable pageable);
    
    // 按VIP状态查询
    List<User> findByIsVip(Boolean isVip);
    Page<User> findByIsVip(Boolean isVip, Pageable pageable);
    
    // 按活跃状态查询
    List<User> findByIsActive(Boolean isActive);
    Page<User> findByIsActive(Boolean isActive, Pageable pageable);
    
    // 按VIP等级查询
    List<User> findByVipLevelGreaterThanEqual(Integer vipLevel);
    Page<User> findByVipLevelGreaterThanEqual(Integer vipLevel, Pageable pageable);
    
    // 按消费金额查询
    List<User> findByTotalSpentGreaterThanEqual(Double amount);
    Page<User> findByTotalSpentGreaterThanEqual(Double amount, Pageable pageable);
    
    // 按积分查询
    List<User> findByPointsGreaterThanEqual(Integer points);
    Page<User> findByPointsGreaterThanEqual(Integer points, Pageable pageable);
    
    // 复合查询
    Page<User> findByRoleAndIsActive(String role, Boolean isActive, Pageable pageable);
    Page<User> findByIsVipAndIsActive(Boolean isVip, Boolean isActive, Pageable pageable);
    
    // 搜索功能
    @Query("SELECT u FROM User u WHERE " +
           "u.username LIKE %:keyword% OR " +
           "u.email LIKE %:keyword% OR " +
           "u.realName LIKE %:keyword% OR " +
           "u.phoneNumber LIKE %:keyword%")
    Page<User> searchUsers(@Param("keyword") String keyword, Pageable pageable);
    
    // 统计查询
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") String role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.isVip = true")
    long countVipUsers();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    long countActiveUsers();
    
    @Query("SELECT COALESCE(SUM(u.totalSpent), 0) FROM User u")
    Double getTotalRevenue();
    
    @Query("SELECT COALESCE(AVG(u.totalSpent), 0) FROM User u WHERE u.totalSpent > 0")
    Double getAverageSpent();
}