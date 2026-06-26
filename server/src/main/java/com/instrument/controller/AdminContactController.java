package com.instrument.controller;

import com.instrument.entity.ContactMessage;
import com.instrument.service.ContactMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/rollins-waimao/messages")
@RequiredArgsConstructor
public class AdminContactController {
    private final ContactMessageService contactMessageService;
    private static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 显示联系消息管理页面，支持状态筛选和分页
     */
    @GetMapping
    public String showContactMessages(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ContactMessage> messagePage;

        // 将状态字符串转换为Boolean类型的processed参数
        Boolean processed = null;
        if ("processed".equals(status)) {
            processed = true;
        } else if ("unprocessed".equals(status)) {
            processed = false;
        }
        // 根据processed参数筛选消息
        if (processed != null) {
            messagePage = contactMessageService.getMessagesByProcessedStatus(processed, pageable);
        } else {
            messagePage = contactMessageService.getAllMessages(pageable);
        }

        // 获取统计数据
        long totalMessages = contactMessageService.countAllMessages();
        long processedCount = contactMessageService.countByProcessedStatus(true);
        long unprocessedCount = totalMessages - processedCount;

        model.addAttribute("messages", messagePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", messagePage.getTotalPages());
        model.addAttribute("totalItems", messagePage.getTotalElements());
        model.addAttribute("totalMessages", totalMessages);
        model.addAttribute("processedCount", processedCount);
        model.addAttribute("unprocessedCount", unprocessedCount);
        model.addAttribute("status", status);

        return "admin/contact-messages";
    }

    /**
     * 获取单个消息详情（用于模态框）
     */
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getMessageDetails(@PathVariable Long id) {
        ContactMessage message = contactMessageService.getMessageById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid message ID: " + id));

        Map<String, Object> response = new HashMap<>();
        response.put("id", message.getId());
        response.put("name", message.getName());
        response.put("email", message.getEmail());
        response.put("phone", message.getPhone());
        response.put("subject", message.getSubject());
        response.put("message", message.getMessage());
        response.put("createdAt", message.getCreatedAt().toString());
        response.put("processed", message.isProcessed());
        response.put("processedAt", message.getProcessedAt() != null ? message.getProcessedAt().toString() : null);
        response.put("processedBy", message.getProcessedBy());
        response.put("notes", message.getNotes());

        return ResponseEntity.ok(response);
    }

    /**
     * 标记消息为已处理
     */
    @PostMapping("/{id}/process")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> processMessage(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String processedBy = request.get("processedBy");
        String notes = request.get("notes");

        try {
            ContactMessage processedMessage = contactMessageService.markAsProcessed(id, processedBy, notes);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "消息已成功标记为处理");
            response.put("processedAt", processedMessage.getProcessedAt().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}