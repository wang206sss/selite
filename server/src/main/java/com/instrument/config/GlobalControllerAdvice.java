package com.instrument.config;

import com.instrument.service.SocialLinkService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    private final SocialLinkService socialLinkService;

    public GlobalControllerAdvice(SocialLinkService socialLinkService) {
        this.socialLinkService = socialLinkService;
    }

    @ModelAttribute("socialLinks")
    public Object socialLinks() {
        return socialLinkService.getVisible();
    }

    /**
     * 404 页面不存在 — 显示友好的 404 页面
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handle404(HttpServletRequest request, NoResourceFoundException ex) {
        log.warn("404 页面不存在: {} {}", request.getMethod(), request.getRequestURI());
        ModelAndView mav = new ModelAndView();
        mav.setViewName("404");
        mav.addObject("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        mav.addObject("url", request.getMethod() + " " + request.getRequestURI());
        return mav;
    }

    /**
     * 通用异常处理 — 显示友好的错误页面，不暴露堆栈信息
     */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleError(HttpServletRequest request, Exception ex) {
        // 服务端记录完整堆栈，方便排查
        log.error("请求异常: {} {} — {}: {}", request.getMethod(), request.getRequestURI(),
                ex.getClass().getSimpleName(), ex.getMessage(), ex);

        ModelAndView mav = new ModelAndView();
        mav.setViewName("error");
        mav.addObject("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        mav.addObject("status", 500);
        mav.addObject("error", "服务器内部错误，请稍后重试");
        return mav;
    }
}
