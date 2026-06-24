package com.instrument.repository;

import com.instrument.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    long countByCreatedAtAfter(LocalDateTime createdAt);

    long countByStatus(Order.OrderStatus status);

    Order findByOrderNumber(String orderNumber);

    List<Order> findByUserId(Long userId);

    List<Order> findByStatusAndCreatedAtBetween(
            Order.OrderStatus status,
            LocalDateTime start,
            LocalDateTime end);

    // 分页查询（使用 @Query 避免 "Order" 和 "OrderBy" 关键字歧义）
    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o ORDER BY o.createdAt DESC")
    Page<Order> findAllSortedByCreatedAtDesc(Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.createdAt DESC")
    Page<Order> findByStatusSortedByCreatedAtDesc(@org.springframework.data.repository.query.Param("status") Order.OrderStatus status, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o WHERE o.orderNumber LIKE %:orderNumber% ORDER BY o.createdAt DESC")
    Page<Order> findByOrderNumberContaining(@org.springframework.data.repository.query.Param("orderNumber") String orderNumber, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o WHERE o.orderNumber LIKE %:orderNumber% AND o.status = :status ORDER BY o.createdAt DESC")
    Page<Order> findByOrderNumberContainingAndStatus(@org.springframework.data.repository.query.Param("orderNumber") String orderNumber, @org.springframework.data.repository.query.Param("status") Order.OrderStatus status, Pageable pageable);
}