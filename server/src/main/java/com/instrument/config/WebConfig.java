package com.instrument.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.base-dir:uploads}")
    private String uploadBaseDir;

    @Autowired
    private LocaleChangeInterceptor localeChangeInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/api/**", "/static/**", "/uploads/**", "/rollins-waimao/api/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射后台与前台的上传根目录
        String base = uploadBaseDir.endsWith("/") ? uploadBaseDir : uploadBaseDir + "/";
        registry.addResourceHandler("/uploads/rollins-waimao/**")
                .addResourceLocations("file:" + base + "admin/")
                .setCachePeriod(3600);
        registry.addResourceHandler("/uploads/public/**")
                .addResourceLocations("file:" + base + "public/")
                .setCachePeriod(3600);
        registry.addResourceHandler("/uploads/videos/**")
                .addResourceLocations("file:uploaded_files/videos/")
                .setCachePeriod(3600);
        // 通用上传目录（首页等静态资源）
        registry.addResourceHandler("/uploads/home/**")
                .addResourceLocations("file:uploaded_files/home/")
                .setCachePeriod(3600);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // CORS 由 Spring Security CorsConfigurationSource bean 统一管理
        // 此处不做额外配置，避免与 Spring Security 的 CORS 冲突
    }
}