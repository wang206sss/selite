package com.instrument.controller;

import com.instrument.entity.ContactMessage;
import com.instrument.service.ContactMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ContactController {
    private final ContactMessageService contactMessageService;

    /**
     * 显示联系表单页面
     */
    @GetMapping("/contact")
    public String showContactForm(Model model) {
        model.addAttribute("contactMessage", new ContactMessage());
        // Google Maps 多位置：用 | 分隔，每处格式为 "名称,城市" 或 "纬度,经度"
        model.addAttribute("contactMapQuery",
            "Zhangbei+Zhangjiakou+Hebei+China|"
            + "Beijing+China|"
            + "Boston+MA+USA");
        return "contact";
    }

    /**
     * 处理联系表单提交（支持普通表单和AJAX请求）
     */
    @PostMapping("/contact")
    @ResponseBody
    public java.util.Map<String, Object> submitContactForm(
            @Valid @ModelAttribute ContactMessage contactMessage,
            BindingResult bindingResult,
            @RequestParam(required = false, defaultValue = "联系我们") String source) {
        java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
        if (bindingResult.hasErrors()) {
            result.put("success", false);
            result.put("message", "请检查表单填写是否完整");
            return result;
        }
        try {
            contactMessage.setSource(source);
            contactMessage.setCreatedAt(LocalDateTime.now());
            contactMessage.setProcessed(false);
            contactMessageService.saveMessage(contactMessage);
            result.put("success", true);
            result.put("message", "您的留言已成功提交，我们会尽快回复您！");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "提交失败，请稍后重试");
        }
        return result;
    }


}