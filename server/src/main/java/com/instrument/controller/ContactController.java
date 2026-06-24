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
        return "contact";
    }

    /**
     * 处理联系表单提交
     */
    @PostMapping("/contact")
    public String submitContactForm(@Valid @ModelAttribute ContactMessage contactMessage,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false, defaultValue = "联系我们") String source,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "contact";
        }

        try {
            contactMessage.setSource(source);
            contactMessage.setCreatedAt(LocalDateTime.now());
            contactMessage.setProcessed(false);
            contactMessageService.saveMessage(contactMessage);
            redirectAttributes.addFlashAttribute("successMessage", "您的留言已成功提交，我们会尽快回复您！");
            // 根据来源重定向回对应页面
            if ("首页".equals(source)) {
                return "redirect:/#contact";
            }
            return "redirect:/contact";
        } catch (Exception e) {
            bindingResult.rejectValue("", null, "提交失败，请稍后重试：" + e.getMessage());
            return "contact";
        }
    }


}