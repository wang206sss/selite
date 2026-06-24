package com.instrument.mp.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** 请求过滤器 — 每个请求进入时解析语言到 ThreadLocal */
@Component
@Order(1)
public class LanguageFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            if (request instanceof HttpServletRequest httpReq) {
                LanguageContext.resolve(httpReq);
            }
            chain.doFilter(request, response);
        } finally {
            LanguageContext.clear(); // 请求结束清理，防止内存泄漏
        }
    }
}
