package com.instrument.controller;

import com.instrument.entity.Order;
import com.instrument.entity.User;
import com.instrument.repository.OrderRepository;
import com.instrument.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/user")
public class UserPageController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserPageController(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        User user = currentUser();
        if (user == null) return "redirect:/auth/login";
        List<Order> orders = orderRepository.findByUserId(user.getId());
        orders.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        // 构建视图用的订单数据（含解析后的商品明细+中文状态）
        List<Map<String, Object>> orderViews = new ArrayList<>();
        for (Order order : orders) {
            Map<String, Object> ov = new LinkedHashMap<>();
            ov.put("orderNumber", order.getOrderNumber());
            ov.put("totalAmount", order.getTotalAmount());
            ov.put("customerName", order.getCustomerName());
            ov.put("shippingAddress", order.getShippingAddress());
            ov.put("createdAt", order.getCreatedAt());
            ov.put("statusCode", order.getStatus().name());
            ov.put("statusText", getStatusText(order.getStatus()));
            // 解析商品明细
            List<Map<String, Object>> items = parseItems(order.getItemsJson());
            ov.put("itemCount", items.size());
            ov.put("items", items);
            orderViews.add(ov);
        }
        model.addAttribute("orderViews", orderViews);
        model.addAttribute("username", user.getUsername());
        return "user/orders";
    }

    private String getStatusText(Order.OrderStatus status) {
        switch (status) {
            case PENDING: return "待处理";
            case SHIPPED: return "已发货";
            case DELIVERED: return "已送达";
            default: return status.name();
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseItems(String itemsJson) {
        if (itemsJson == null || itemsJson.isEmpty()) return Collections.emptyList();
        try {
            return objectMapper.readValue(itemsJson, List.class);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User user = currentUser();
        if (user == null) return "redirect:/auth/login";
        model.addAttribute("user", user);
        return "user/profile";
    }
}
