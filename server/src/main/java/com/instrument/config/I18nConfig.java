package com.instrument.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

@Configuration
public class I18nConfig {

    /**
     * 消息源 — classpath:i18n/messages*.properties
     * 开发期缓存0秒热加载，生产环境通过 spring.messages.cache-duration 覆盖
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource ms = new ReloadableResourceBundleMessageSource();
        ms.setBasename("classpath:i18n/messages");
        ms.setDefaultEncoding("UTF-8");
        ms.setCacheSeconds(0);                          // 开发期0缓存，热加载
        ms.setUseCodeAsDefaultMessage(false);           // key不存在返回null，触发降级
        ms.setFallbackToSystemLocale(false);            // 关闭系统Locale回退，统一降级默认文件
        return ms;
    }

    /**
     * Cookie语言解析器 — lang cookie 30天
     */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        resolver.setCookieMaxAge(30 * 24 * 60 * 60);   // 30天
        resolver.setCookiePath("/");
        return resolver;
    }

    /**
     * 语言切换拦截器 — 参数名 lang
     * 已在 WebConfig.addInterceptors() 中注册
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }
}
