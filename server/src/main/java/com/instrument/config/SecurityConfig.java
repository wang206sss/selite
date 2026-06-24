package com.instrument.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@ComponentScan(basePackages = "com.instrument")
public class SecurityConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000", "http://127.0.0.1:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable()) // 暂时禁用CSRF保护
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(HttpMethod.GET, "/products/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/index", "/about", "/executive-detail", "/yishujia", "/products", "/authentication", "/company-profile", "/news/**", "/contact", "/anti-counterfeit", "/articles/**", "/artists/**", "/shop", "/cart", "/checkout", "/checkout/**", "/search", "/terms", "/privacy", "/categories/**", "/blog/**", "/support", "/gallery/**", "/events/**", "/testimonials", "/shipping", "/returns", "/track-order", "/sitemap").permitAll()
                .requestMatchers(HttpMethod.POST, "/login", "/register", "/api/login").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/api/cart/**", "/checkout/submit").permitAll()  // 购物车API和下单允许游客访问
                .requestMatchers(HttpMethod.POST, "/products/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/admin/products/*/delete").hasRole("ADMIN")
                .requestMatchers("/admin/login-test").permitAll()
                .requestMatchers("/test-password").permitAll()
                .requestMatchers("/admin/test-spec-data").permitAll()
                .requestMatchers("/admin/create-test-products").permitAll()
                .requestMatchers("/admin/news-management/debug/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/admin/anti-counterfeit/verify").permitAll()  // 前台防伪查询API，无需登录
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/user/**").authenticated()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {
                    System.out.println("登录成功处理器被调用");
                    System.out.println("用户名: " + authentication.getName());
                    System.out.println("权限: " + authentication.getAuthorities());
                    
                    // 根据用户角色重定向
                    boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
                    
                    if (isAdmin) {
                        System.out.println("重定向到管理后台");
                        response.sendRedirect("/admin");
                    } else {
                        System.out.println("重定向到首页");
                        response.sendRedirect("/");
                    }
                })
                .failureHandler((request, response, exception) -> {
                    System.out.println("登录失败处理器被调用");
                    System.out.println("异常: " + exception.getMessage());
                    response.sendRedirect("/auth/login?error=true");
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> {
                    String targetUrl;
                    
                    // 检查authentication是否为null
                    if (authentication != null) {
                        // 根据用户角色确定退出后重定向的页面
                        boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
                        
                        if (isAdmin) {
                            // 管理员退出后重定向到登录页面
                            targetUrl = "/auth/login";
                        } else {
                            // 普通用户退出后重定向到当前浏览页面
                            String referer = request.getHeader("Referer");
                            targetUrl = (referer != null && !referer.isEmpty()) ? referer : "/";
                        }
                    } else {
                        // 如果authentication为null，默认重定向到首页
                        targetUrl = "/";
                    }
                    
                    response.sendRedirect(targetUrl);
                })
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public org.springframework.security.web.context.SecurityContextRepository securityContextRepository() {
        return new org.springframework.security.web.context.HttpSessionSecurityContextRepository();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}