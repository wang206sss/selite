package com.instrument.service;

import com.instrument.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Map;

public interface OrderService {

    /**
     * 带条件分页查询订单数据
     */
    Page<Order> findWithFilters(Map<String, Object> params, Pageable pageable);

    /**
     * 根据ID查询订单详情
     */
    Order findById(Long id);

    /**
     * 更新订单状态
     */
    void updateOrderStatus(Long id, Order.OrderStatus status);

    /**
     * 取消订单
     */
    void cancelOrder(Long id);

    /**
     * 删除订单
     */
    void deleteOrder(Long id);

    /**
     * 获取订单统计数据
     */
    Map<String, Object> getOrderStatistics();
}