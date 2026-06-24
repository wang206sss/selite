package com.instrument.service.impl;

import com.instrument.entity.User;
import com.instrument.repository.UserRepository;
import com.instrument.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserDetailsService, UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    // 基础CRUD操作
    @Override
    @Transactional
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已被注册");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }
        if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()
            && userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new RuntimeException("手机号已被注册");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setIsActive(true);
        
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 检查用户名和邮箱唯一性
        if (!existingUser.getUsername().equals(user.getUsername()) && 
            userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已被注册");
        }
        if (!existingUser.getEmail().equals(user.getEmail()) && 
            userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        existingUser.setUsername(user.getUsername());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());
        // 手机号唯一性检查
        if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()
            && !user.getPhoneNumber().equals(existingUser.getPhoneNumber())
            && userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new RuntimeException("手机号已被其他用户使用");
        }
        existingUser.setPhoneNumber(user.getPhoneNumber());
        existingUser.setRealName(user.getRealName());
        existingUser.setAvatarUrl(user.getAvatarUrl());
        existingUser.setIsVip(user.getIsVip());
        existingUser.setVipLevel(user.getVipLevel());
        existingUser.setPoints(user.getPoints());
        existingUser.setTotalSpent(user.getTotalSpent());
        existingUser.setIsActive(user.getIsActive());
        existingUser.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // 分页查询
    @Override
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    public Page<User> getUsersByRole(String role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    @Override
    public Page<User> getUsersByVipStatus(Boolean isVip, Pageable pageable) {
        return userRepository.findByIsVip(isVip, pageable);
    }

    @Override
    public Page<User> getUsersByActiveStatus(Boolean isActive, Pageable pageable) {
        return userRepository.findByIsActive(isActive, pageable);
    }

    @Override
    public Page<User> getUsersByVipLevel(Integer vipLevel, Pageable pageable) {
        return userRepository.findByVipLevelGreaterThanEqual(vipLevel, pageable);
    }

    @Override
    public Page<User> getUsersByMinSpent(Double amount, Pageable pageable) {
        return userRepository.findByTotalSpentGreaterThanEqual(amount, pageable);
    }

    @Override
    public Page<User> getUsersByMinPoints(Integer points, Pageable pageable) {
        return userRepository.findByPointsGreaterThanEqual(points, pageable);
    }

    // 搜索功能
    @Override
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable);
    }

    // 用户状态管理
    @Override
    @Transactional
    public void activateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(!user.getIsActive());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    // 密码管理
    @Override
    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resetPassword(Long userId) {
        changePassword(userId, "123456"); // 默认密码
    }

    // VIP管理
    @Override
    @Transactional
    public void upgradeToVip(Long userId, Integer vipLevel) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsVip(true);
        user.setVipLevel(vipLevel);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void downgradeFromVip(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsVip(false);
        user.setVipLevel(0);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateVipLevel(Long userId, Integer vipLevel) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setVipLevel(vipLevel);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    // 积分管理
    @Override
    @Transactional
    public void addPoints(Long userId, Integer points) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPoints(user.getPoints() + points);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deductPoints(Long userId, Integer points) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPoints(Math.max(0, user.getPoints() - points));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void setPoints(Long userId, Integer points) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPoints(points);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    // 消费统计
    @Override
    @Transactional
    public void updateTotalSpent(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setTotalSpent(amount);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void addToTotalSpent(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setTotalSpent(user.getTotalSpent() + amount);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    // 统计信息
    @Override
    public long getTotalUserCount() {
        return userRepository.count();
    }

    @Override
    public long getActiveUserCount() {
        return userRepository.countActiveUsers();
    }

    @Override
    public long getVipUserCount() {
        return userRepository.countVipUsers();
    }

    @Override
    public long getUserCountByRole(String role) {
        return userRepository.countByRole(role);
    }

    @Override
    public Double getTotalRevenue() {
        Double revenue = userRepository.getTotalRevenue();
        return revenue != null ? revenue : 0.0;
    }

    @Override
    public Double getAverageSpent() {
        Double average = userRepository.getAverageSpent();
        return average != null ? average : 0.0;
    }

    // 批量操作
    @Override
    @Transactional
    public void activateUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        users.forEach(user -> {
            user.setIsActive(true);
            user.setUpdatedAt(LocalDateTime.now());
        });
        userRepository.saveAll(users);
    }

    @Override
    @Transactional
    public void deactivateUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        users.forEach(user -> {
            user.setIsActive(false);
            user.setUpdatedAt(LocalDateTime.now());
        });
        userRepository.saveAll(users);
    }

    @Override
    @Transactional
    public void deleteUsers(List<Long> userIds) {
        userRepository.deleteAllById(userIds);
    }

    @Override
    @Transactional
    public void upgradeUsersToVip(List<Long> userIds, Integer vipLevel) {
        List<User> users = userRepository.findAllById(userIds);
        users.forEach(user -> {
            user.setIsVip(true);
            user.setVipLevel(vipLevel);
            user.setUpdatedAt(LocalDateTime.now());
        });
        userRepository.saveAll(users);
    }

    // 验证方法
    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Override
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    @Override
    public boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // 兼容原有方法
    @Transactional
    public void registerUser(User user) {
        createUser(user);
    }

    public long getUserCount() {
        return getTotalUserCount();
    }
}