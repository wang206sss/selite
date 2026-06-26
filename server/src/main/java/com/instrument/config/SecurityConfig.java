package com.instrument.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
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

    /**
     * 管理员 SecurityFilterChain — 单独的登录页 /rollins-waimao/login，单独的登录处理URL
     */
    @Bean
    @Order(1)
    SecurityFilterChain adminSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/rollins-waimao/**")
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/rollins-waimao/login").permitAll()
                .requestMatchers("/rollins-waimao/login-test").permitAll()
                .requestMatchers("/rollins-waimao/test-spec-data").permitAll()
                .requestMatchers("/rollins-waimao/create-test-products").permitAll()
                .requestMatchers("/rollins-waimao/news-management/debug/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/rollins-waimao/anti-counterfeit/verify").permitAll()
                .anyRequest().hasRole("ADMIN")
            )
            .formLogin(form -> form
                .loginPage("/rollins-waimao/login")
                .loginProcessingUrl("/rollins-waimao/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    if (isAdmin) {
                        response.sendRedirect("/rollins-waimao");
                    } else {
                        // 非管理员账号尝试登录管理后台
                        response.sendRedirect("/rollins-waimao/login?error=true");
                    }
                })
                .failureHandler((request, response, exception) -> {
                    response.sendRedirect("/rollins-waimao/login?error=true");
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/rollins-waimao/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessUrl("/rollins-waimao/login?logout=true")
                .permitAll()
            );
        return http.build();
    }

    /**
     * 普通用户 / 公开访问 SecurityFilterChain
     */
    @Bean
    @Order(2)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(HttpMethod.GET, "/products/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/index", "/about", "/executive-detail", "/yishujia",
                    "/products", "/authentication", "/company-profile", "/news/**", "/contact",
                    "/anti-counterfeit", "/articles/**", "/artists/**", "/shop", "/cart", "/checkout",
                    "/checkout/**", "/search", "/terms", "/privacy", "/categories/**", "/blog/**",
                    "/support", "/gallery/**", "/events/**", "/testimonials", "/shipping", "/returns",
                    "/track-order", "/sitemap").permitAll()
                .requestMatchers(HttpMethod.POST, "/login", "/register", "/api/login").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/api/cart/**", "/checkout/submit").permitAll()
                .requestMatchers("/api/reviews/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/products/**").authenticated()
                .requestMatchers("/user/**").authenticated()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    if (isAdmin) {
                        response.sendRedirect("/rollins-waimao");
                    } else {
                        response.sendRedirect("/");
                    }
                })
                .failureHandler((request, response, exception) -> {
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
                    if (authentication != null) {
                        boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                        if (isAdmin) {
                            targetUrl = "/rollins-waimao/login";
                        } else {
                            String referer = request.getHeader("Referer");
                            targetUrl = (referer != null && !referer.isEmpty()) ? referer : "/";
                        }
                    } else {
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
