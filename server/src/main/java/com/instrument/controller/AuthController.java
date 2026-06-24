package com.instrument.controller;

import com.instrument.entity.User;
import com.instrument.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserServiceImpl userService;

    public AuthController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(value = "error", required = false) String error,
                           @RequestParam(value = "logout", required = false) String logout,
                           Model model) {
        
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误");
        }
        
        if (logout != null) {
            model.addAttribute("success", "您已成功退出登录");
        }
        
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("username") String username,
                          @RequestParam("email") String email,
                          @RequestParam("password") String password,
                          @RequestParam("confirmPassword") String confirmPassword,
                          @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                          Model model) {

        // 创建用户对象用于回显
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);

        // 验证密码一致性
        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "两次输入的密码不一致");
            model.addAttribute("user", user);
            return "auth/register";
        }

        // 验证密码长度
        if (password.length() < 6) {
            model.addAttribute("errorMessage", "密码长度至少为6位");
            model.addAttribute("user", user);
            return "auth/register";
        }

        // 验证用户名长度
        if (username.length() < 3 || username.length() > 20) {
            model.addAttribute("errorMessage", "用户名长度应在3-20个字符之间");
            model.addAttribute("user", user);
            return "auth/register";
        }

        // 验证手机号格式
        if (phoneNumber != null && !phoneNumber.isEmpty() && !phoneNumber.matches("^1[3-9]\\d{9}$")) {
            model.addAttribute("errorMessage", "请输入有效的11位手机号码");
            model.addAttribute("user", user);
            return "auth/register";
        }

        try {
            // 设置密码
            user.setPassword(password);
            userService.registerUser(user);
            model.addAttribute("successMessage", "注册成功！请登录。");
            return "auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("user", user);
            return "auth/register";
        }
    }
}