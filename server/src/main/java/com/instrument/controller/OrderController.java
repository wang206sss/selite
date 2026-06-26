package com.instrument.controller;

import com.instrument.entity.Order;
import com.instrument.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rollins-waimao/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 显示订单管理页面
     */
    // 订单管理主列表页
    @GetMapping
    public String index(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderNumber,
            @RequestParam(required = false) String status,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Map<String, Object> params = new HashMap<>();
        params.put("orderNumber", orderNumber);
        params.put("status", status);

        Page<Order> orderPage = orderService.findWithFilters(params, pageable);

        // 为每个订单提取商品名称摘要
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        Map<Long, String> productSummaryMap = new HashMap<>();
        for (Order order : orderPage.getContent()) {
            try {
                if (order.getItemsJson() != null && !order.getItemsJson().isEmpty()) {
                    List<Map<String, Object>> items = mapper.readValue(order.getItemsJson(),
                        new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>(){});
                    List<String> names = new java.util.ArrayList<>();
                    for (Map<String, Object> item : items) {
                        Object name = item.get("name");
                        Object qty = item.get("quantity");
                        if (name != null) {
                            names.add(name.toString() + (qty != null ? " x" + qty : ""));
                        }
                    }
                    productSummaryMap.put(order.getId(), String.join(", ", names));
                }
            } catch (Exception e) {
                productSummaryMap.put(order.getId(), "");
            }
        }

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("productSummary", productSummaryMap);
        model.addAttribute("totalItems", orderPage.getTotalElements());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("activePage", "orders");
        model.addAttribute("searchParams", params);

        return "admin/orders";
    }

    /**
     * 查看订单详情
     */
    @GetMapping("/view/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("activePage", "orders");

        // 解析商品明细
        if (order.getItemsJson() != null && !order.getItemsJson().isEmpty()) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.List<Map<String, Object>> items = mapper.readValue(order.getItemsJson(),
                    new com.fasterxml.jackson.core.type.TypeReference<java.util.List<Map<String, Object>>>(){});
                model.addAttribute("orderItems", items);
            } catch (Exception e) {
                model.addAttribute("orderItems", java.util.Collections.emptyList());
            }
        } else {
            model.addAttribute("orderItems", java.util.Collections.emptyList());
        }

        return "admin/order-detail";
    }

    /**
     * 更新订单状态
     */
    @PostMapping("/update-status/{id}")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, Order.OrderStatus.valueOf(status.toUpperCase()));
            redirectAttributes.addFlashAttribute("message", "订单状态更新成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "操作失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/rollins-waimao/orders/view/" + id;
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel/{id}")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("message", "订单已成功取消！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "取消订单失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/rollins-waimao/orders";
    }

    /**
     * 删除订单（软删除）
     */
    @PostMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
            redirectAttributes.addFlashAttribute("message", "订单删除成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "删除订单失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/rollins-waimao/orders";
    }
}