package com.instrument.controller;

import com.instrument.entity.Product;
import com.instrument.entity.User;
import com.instrument.service.AntiCounterfeitService;
import com.instrument.service.ProductService;
import com.instrument.service.TranslationService;
import com.instrument.service.impl.UserServiceImpl;
import com.instrument.util.ProductConverter;
import com.instrument.vo.ProductDetailVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
// CORS 配置由 WebConfig 统一管理，此处不再重复声明
public class ApiController {

    private final ProductService productService;
    private final UserServiceImpl userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final ProductConverter productConverter;
    private final AntiCounterfeitService antiCounterfeitService;
    private final TranslationService translationService;

    public ApiController(ProductService productService, UserServiceImpl userService,
                        AuthenticationManager authenticationManager,
                        SecurityContextRepository securityContextRepository,
                        ProductConverter productConverter,
                        AntiCounterfeitService antiCounterfeitService,
                        TranslationService translationService) {
        this.productService = productService;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.productConverter = productConverter;
        this.antiCounterfeitService = antiCounterfeitService;
        this.translationService = translationService;
    }

    // 登录API（支持AJAX弹窗登录 + session持久化）
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest,
                                                      HttpServletRequest request,
                                                      HttpServletResponse response) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        Map<String, Object> resp = new HashMap<>();

        try {
            // 验证用户凭据
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );

            // 设置认证信息并持久化到session
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            // 查询用户档案信息返回给前端
            Optional<User> userOpt = userService.getUserByUsername(username);

            resp.put("success", true);
            resp.put("message", "登录成功");
            resp.put("username", username);
            if (userOpt.isPresent()) {
                User u = userOpt.get();
                resp.put("realName", u.getRealName() != null ? u.getRealName() : "");
                resp.put("phone", u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
                resp.put("email", u.getEmail() != null ? u.getEmail() : "");
            }

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            resp.put("success", false);
            resp.put("message", "用户名或密码错误");
            return ResponseEntity.badRequest().body(resp);
        }
    }

    // 获取产品列表
    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getAllProducts(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", products.getContent());
        response.put("currentPage", products.getNumber());
        response.put("totalPages", products.getTotalPages());
        response.put("totalItems", products.getTotalElements());
        
        return ResponseEntity.ok(response);
    }

    // 获取单个产品详情
    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDetailVO> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        // 将Product对象转换为ProductDetailVO对象，处理图片和规格数据
        ProductDetailVO productDetailVO = productConverter.convertToProductDetailVO(product);
        return ResponseEntity.ok(productDetailVO);
    }

    // 创建产品
    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productService.saveProduct(product);
        return ResponseEntity.ok(savedProduct);
    }

    // 更新产品
    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        Product updatedProduct = productService.saveProduct(product);
        return ResponseEntity.ok(updatedProduct);
    }

    // 删除产品
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    // 获取首页数据
    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomeData() {
        Pageable pageable = PageRequest.of(0, 6);
        List<Product> featuredProducts = productService.getAllProducts(pageable).getContent();
        
        Map<String, Object> response = new HashMap<>();
        response.put("featuredProducts", featuredProducts);
        response.put("totalProducts", productService.getAllProducts().size());
        
        return ResponseEntity.ok(response);
    }

    // 获取统计数据（管理后台用）
    @GetMapping("/rollins-waimao/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productService.getAllProducts().size());
        stats.put("totalOrders", 0); // TODO: 实现订单服务
        stats.put("totalUsers", 0);  // TODO: 实现用户服务
        stats.put("totalRevenue", 0.0); // TODO: 实现收入统计

        return ResponseEntity.ok(stats);
    }

    // 测试翻译API
    @PostMapping("/translate/test")
    public ResponseEntity<Map<String, Object>> testTranslate(@RequestBody Map<String, String> body) {
        Map<String, Object> resp = new HashMap<>();
        String text = body.getOrDefault("text", "萨克斯");
        String sourceLang = body.getOrDefault("sourceLang", "zh");
        String targetLang = body.getOrDefault("targetLang", "en");

        try {
            String translated = translationService.translate(text, sourceLang, targetLang);
            if (translated != null && !translated.equals(text)) {
                resp.put("success", true);
                resp.put("translated", translated);
                resp.put("message", "翻译成功");
            } else {
                resp.put("success", false);
                resp.put("message", "翻译失败：API返回结果与原文相同，请检查配置和网络");
            }
        } catch (Exception e) {
            resp.put("success", false);
            resp.put("message", "翻译异常: " + e.getMessage());
        }
        return ResponseEntity.ok(resp);
    }

}