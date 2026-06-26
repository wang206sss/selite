package com.instrument.controller;

import com.instrument.entity.Product;
import com.instrument.entity.User;
import com.instrument.service.ProductService;
import com.instrument.service.UserService;
import com.instrument.service.CategoryService;
import com.instrument.entity.Category;
import com.instrument.entity.Category.CategoryType;
import com.instrument.entity.ContactMessage;
import com.instrument.service.ContactMessageService;
import com.instrument.service.OrderService;
import com.instrument.service.NewsService;
import com.instrument.repository.ContactMessageRepository;
import com.instrument.repository.GiftPackageRepository;
import com.instrument.repository.TranslationConfigRepository;
import com.instrument.repository.TranslationCacheRepository;
import com.instrument.entity.TranslationConfig;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.BeanUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import org.slf4j.Logger;
import java.time.LocalDateTime;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;
import java.io.File;

@Controller
@RequestMapping("/rollins-waimao")
public class AdminController {
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final ProductService productService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ContactMessageService contactMessageService;
    private final ContactMessageRepository contactMessageRepository;
    private final NewsService newsService;
    private final OrderService orderService;
    private final GiftPackageRepository giftPackageRepository;
    private final TranslationConfigRepository translationConfigRepository;
    private final TranslationCacheRepository translationCacheRepository;

    public AdminController(ProductService productService, UserService userService, CategoryService categoryService, ContactMessageService contactMessageService, ContactMessageRepository contactMessageRepository, NewsService newsService, OrderService orderService, GiftPackageRepository giftPackageRepository, TranslationConfigRepository translationConfigRepository, TranslationCacheRepository translationCacheRepository) {
        this.productService = productService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.contactMessageService = contactMessageService;
        this.contactMessageRepository = contactMessageRepository;
        this.newsService = newsService;
        this.orderService = orderService;
        this.giftPackageRepository = giftPackageRepository;
        this.translationConfigRepository = translationConfigRepository;
        this.translationCacheRepository = translationCacheRepository;
    }

    // 特色产品列表页面
    @GetMapping("/products/featured")
    public String featuredProducts(Model model) {
        List<Product> featuredProducts = productService.getFeaturedProducts();
        model.addAttribute("featuredProducts", featuredProducts);
        model.addAttribute("activePage", "featured_products");
        return "admin/featured-products";
    }

    // 管理员登录页面（独立于普通用户登录）
    @GetMapping("/login")
    public String adminLogin(@RequestParam(value = "error", required = false) String error,
                             @RequestParam(value = "logout", required = false) String logout,
                             Model model) {
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误，或您没有管理员权限");
        }
        if (logout != null) {
            model.addAttribute("success", "您已成功退出管理后台");
        }
        return "admin/login";
    }

    // 管理后台首页
    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("totalProducts", productService.getTotalProductCount());
        model.addAttribute("totalOrders", orderService.getOrderStatistics().get("totalOrders"));
        model.addAttribute("totalUsers", userService.getTotalUserCount());
        model.addAttribute("activeUsers", userService.getActiveUserCount());
        model.addAttribute("vipUsers", userService.getVipUserCount());
        model.addAttribute("totalRevenue", userService.getTotalRevenue());
        model.addAttribute("averageSpent", userService.getAverageSpent());
        // 新闻统计数据
        model.addAttribute("totalNews", newsService.getTotalNewsCount());
        model.addAttribute("publishedNewsCount", newsService.getPublishedNewsCount());
        model.addAttribute("unpublishedNewsCount", newsService.getTotalNewsCount() - newsService.getPublishedNewsCount());
        model.addAttribute("featuredNewsCount", newsService.getFeaturedNews().size());
        model.addAttribute("activePage", "dashboard");
        return "admin/dashboard";
    }

    // 表单管理页面
    @GetMapping("/forms")
    public String adminForms(
            Model model,
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("访问表单管理页面，状态: {}, 页码: {}, 每页大小: {}", status, page, size);
        
        try {
            // 设置活动页面
            model.addAttribute("activePage", "forms");
            
            // 创建分页对象
            Pageable pageable = PageRequest.of(page, size);
            Page<ContactMessage> messagePage;
            
            // 根据状态筛选
            Boolean processed = null;
            if ("processed".equals(status)) {
                processed = true;
                log.info("筛选条件: 已处理");
            } else if ("unprocessed".equals(status)) {
                processed = false;
                log.info("筛选条件: 未处理");
            } else {
                log.info("筛选条件: 全部");
            }
            
            // 获取表单数据
            if (processed != null) {
                log.info("调用contactMessageService.getMessagesByProcessedStatus({}, {})", processed, pageable);
                messagePage = contactMessageService.getMessagesByProcessedStatus(processed, pageable);
            } else {
                log.info("调用contactMessageService.getAllMessages({})", pageable);
                messagePage = contactMessageService.getAllMessages(pageable);
            }
            log.info("成功获取表单数据，总记录数: {}", messagePage.getTotalElements());
            
            // 获取统计数据
            log.info("调用contactMessageService.countAllMessages()");
            long totalForms = contactMessageService.countAllMessages();
            log.info("调用contactMessageService.countByProcessedStatus(true)");
            long processedForms = contactMessageService.countByProcessedStatus(true);
            long unprocessedForms = totalForms - processedForms;
            log.info("统计数据 - 总数: {}, 已处理: {}, 未处理: {}", totalForms, processedForms, unprocessedForms);
            
            // 添加页面数据
            model.addAttribute("totalForms", totalForms);
            model.addAttribute("unprocessedForms", unprocessedForms);
            model.addAttribute("processedForms", processedForms);
            model.addAttribute("currentPage", page);
            model.addAttribute("pageSize", size);
            model.addAttribute("totalPages", messagePage.getTotalPages());
            model.addAttribute("status", status);
            
            // 添加表单数据列表
            model.addAttribute("forms", messagePage.getContent());
            log.info("成功添加页面数据，准备返回视图");
            
            return "admin/forms"; 
        } catch (Exception e) {
            log.error("访问表单管理页面时发生错误: {}", e.getMessage(), e);
            throw e; // 重新抛出异常，以便Spring可以捕获并显示错误页面
        }
    }
    
    @PostMapping("/forms/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) boolean processed) {
        
        try {
            // 获取表单数据
            ContactMessage contactMessage = contactMessageService.getMessageById(id)
                    .orElseThrow(() -> new IllegalArgumentException("无效的表单ID: " + id));
            
            // 更新表单数据
            contactMessage.setName(name);
            contactMessage.setEmail(email);
            contactMessage.setPhone(phone);
            contactMessage.setSubject(subject);
            contactMessage.setMessage(message);
            contactMessage.setProcessed(processed);
            
            // 保存更新后的数据
            contactMessageService.saveMessage(contactMessage);
            
            log.info("更新表单ID: " + id + ", 姓名: " + name);
        } catch (Exception e) {
            log.error("更新表单失败: " + e.getMessage());
        }
        
        // 重定向回表单管理页面
        return "redirect:/rollins-waimao/forms";
    }
    
    @PostMapping("/forms/{id}/delete")
    public String deleteForm(@PathVariable Long id) {
        
        try {
            // 检查表单是否存在
            ContactMessage contactMessage = contactMessageService.getMessageById(id)
                    .orElseThrow(() -> new IllegalArgumentException("无效的表单ID: " + id));
            
            // 删除表单数据
            // 使用repository的deleteById方法删除
            contactMessageRepository.deleteById(id);
            
            log.info("删除表单ID: " + id);
        } catch (Exception e) {
            log.error("删除表单失败: " + e.getMessage());
        }
        
        // 重定向回表单管理页面
        return "redirect:/rollins-waimao/forms";
    }

    // 获取单个表单详情（AJAX API）
    @GetMapping("/api/forms/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getFormApi(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            ContactMessage contactMessage = contactMessageService.getMessageById(id)
                    .orElseThrow(() -> new IllegalArgumentException("无效的表单ID: " + id));
            response.put("success", true);
            Map<String, Object> formData = new HashMap<>();
            formData.put("id", contactMessage.getId());
            formData.put("name", contactMessage.getName());
            formData.put("email", contactMessage.getEmail());
            formData.put("phone", contactMessage.getPhone());
            formData.put("subject", contactMessage.getSubject());
            formData.put("message", contactMessage.getMessage());
            formData.put("processed", contactMessage.isProcessed());
            formData.put("source", contactMessage.getSource());
            formData.put("createdAt", contactMessage.getCreatedAt() != null ? contactMessage.getCreatedAt().toString() : null);
            response.put("form", formData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取表单失败: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "获取表单失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 批量删除表单
    @PostMapping("/forms/batch-delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchDeleteForms(@RequestBody Map<String, List<Long>> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Long> ids = body.get("ids");
            if (ids == null || ids.isEmpty()) {
                response.put("success", false);
                response.put("message", "未选择任何表单");
                return ResponseEntity.badRequest().body(response);
            }
            int count = 0;
            for (Long id : ids) {
                if (contactMessageRepository.existsById(id)) {
                    contactMessageRepository.deleteById(id);
                    count++;
                }
            }
            log.info("批量删除表单: {} 条", count);
            response.put("success", true);
            response.put("message", "已删除 " + count + " 条表单");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("批量删除表单失败: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "批量删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 批量处理/取消处理表单
    @PostMapping("/forms/batch-process")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchProcessForms(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Integer> rawIds = (List<Integer>) body.get("ids");
            Boolean processed = (Boolean) body.get("processed");
            if (rawIds == null || rawIds.isEmpty() || processed == null) {
                response.put("success", false);
                response.put("message", "参数不完整");
                return ResponseEntity.badRequest().body(response);
            }
            int count = 0;
            for (Integer rawId : rawIds) {
                Long id = rawId.longValue();
                var opt = contactMessageService.getMessageById(id);
                if (opt.isPresent()) {
                    ContactMessage msg = opt.get();
                    msg.setProcessed(processed);
                    contactMessageService.saveMessage(msg);
                    count++;
                }
            }
            log.info("批量处理表单: {} 条, processed={}", count, processed);
            response.put("success", true);
            response.put("message", "已" + (processed ? "标记为已处理" : "标记为未处理") + " " + count + " 条");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("批量处理表单失败: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "批量操作失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }



    // 产品管理页面
    @GetMapping("/products")
    public String adminProducts(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "latest") String sort,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String priceRange) {
        try {
            // 创建排序对象
            Sort.Direction direction = Sort.Direction.DESC;
            String sortField = "updatedAt";
            
            if ("price_asc".equals(sort)) {
                direction = Sort.Direction.ASC;
                sortField = "price";
            } else if ("price_desc".equals(sort)) {
                sortField = "price";
            } else if ("name_asc".equals(sort)) {
                direction = Sort.Direction.ASC;
                sortField = "name";
            } else if ("name_desc".equals(sort)) {
                sortField = "name";
            } else if ("oldest".equals(sort)) {
                sortField = "createdAt";
            } else if ("latest".equals(sort)) {
                sortField = "updatedAt";
            }
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
            Page<Product> products;

            if (category != null && !category.isEmpty()) {
                products = productService.getProductsByCategory(category, pageable);
            } else if (search != null && !search.trim().isEmpty()) {
                products = productService.searchProducts(search, pageable);
            } else if (priceRange != null && !priceRange.isEmpty()) {
                products = productService.getProductsByPriceRange(priceRange, pageable);
            } else {
                products = productService.getAllProducts(pageable);
            }

            // 添加日志输出产品数量
            log.info("AdminProducts - 产品数量: {}, 分类: {}, 搜索: {}, 价格范围: {}",
                    products.getTotalElements(), category, search, priceRange);

            // 对产品描述进行预处理和清洗
            List<Product> cleanedProducts = new ArrayList<>();
            for (Product product : products.getContent()) {
                Product cleanedProduct = new Product();
                BeanUtils.copyProperties(product, cleanedProduct);
                
                // 清洗描述字段
                String description = product.getDescription();
                if (description != null) {
                    // 检查并移除Base64编码的图片数据或HTML标签
                    if (description.contains("data:image/") || description.contains("<img") || description.length() > 8000) {
                        log.warn("发现异常描述数据，ID: {}, 长度: {}", product.getId(), description.length());
                        cleanedProduct.setDescription("产品描述已处理 - 原数据可能包含无效内容");
                    } else {
                        // 限制描述长度，避免过长内容影响显示
                        if (description.length() > 200) {
                            cleanedProduct.setDescription(description.substring(0, 197) + "...");
                        }
                    }
                }
                
                cleanedProducts.add(cleanedProduct);
            }
            
            model.addAttribute("products", cleanedProducts);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", products.getTotalPages());
            model.addAttribute("size", size);
            model.addAttribute("sort", sort);
            model.addAttribute("totalItems", products.getTotalElements());
            // 全部产品统计数据（非分页数据）
            List<Product> allProducts = productService.getAllProducts();
            model.addAttribute("totalAllProducts", allProducts.size());
            model.addAttribute("totalInStock", allProducts.stream().filter(p -> p.getStockQuantity() > 0).count());
            model.addAttribute("totalOutOfStock", allProducts.stream().filter(p -> p.getStockQuantity() <= 0).count());
            model.addAttribute("selectedCategory", category);
            model.addAttribute("searchKeyword", search);
            model.addAttribute("selectedPriceRange", priceRange);

            // 安全地获取分类数据
            try {
                model.addAttribute("allCategories", categoryService.getCategoriesByType(CategoryType.PRODUCT_CATEGORY));
            } catch (Exception e) {
                log.error("获取分类数据失败", e);
                model.addAttribute("allCategories", new java.util.ArrayList<String>());
            }

            model.addAttribute("activePage", "products");

            return "admin/products";
        } catch (Exception e) {
            log.error("产品管理页面加载失败", e);
            model.addAttribute("error", "页面加载失败: " + e.getMessage());
            model.addAttribute("products", new java.util.ArrayList<Product>());
            model.addAttribute("allCategories", new java.util.ArrayList<String>());
            model.addAttribute("activePage", "products");
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", 0);
            model.addAttribute("totalItems", 0);
            model.addAttribute("selectedCategory", category);
            model.addAttribute("searchKeyword", search);
            model.addAttribute("selectedPriceRange", priceRange);
            return "admin/products";
        }
    }

    // 产品编辑页面
    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return "redirect:/rollins-waimao/products";
        }

        // 确保规格数据字段不为null，避免前端JavaScript解析错误
        if (product.getSpecTypesData() == null || product.getSpecTypesData().trim().isEmpty()) {
            product.setSpecTypesData("[]");
        }
        if (product.getSpecValuesData() == null || product.getSpecValuesData().trim().isEmpty()) {
            product.setSpecValuesData("[]");
        }
        if (product.getPriceInventoryData() == null || product.getPriceInventoryData().trim().isEmpty()) {
            product.setPriceInventoryData("[]");
        }

        log.info("编辑产品 - ID: {}, 规格类型数据: {}, 规格值数据: {}, 价格库存数据: {}",
                id, product.getSpecTypesData(), product.getSpecValuesData(), product.getPriceInventoryData());

        model.addAttribute("product", product);
        try {
            model.addAttribute("allCategories", categoryService.getCategoriesByType(CategoryType.PRODUCT_CATEGORY));
        } catch (Exception e) {
            log.error("获取产品分类失败", e);
            model.addAttribute("allCategories", new java.util.ArrayList<String>());
        }
        try {
            model.addAttribute("brands", categoryService.getCategoriesByType(CategoryType.BRAND));
        } catch (Exception e) {
            log.error("获取品牌分类失败", e);
            model.addAttribute("brands", new java.util.ArrayList<String>());
        }
        try {
            model.addAttribute("tones", categoryService.getCategoriesByType(CategoryType.TONE));
        } catch (Exception e) {
            log.error("获取调性分类失败", e);
            model.addAttribute("tones", new java.util.ArrayList<String>());
        }
        // 赠品列表
        try {
            model.addAttribute("allGiftPackages", giftPackageRepository.findAll());
        } catch (Exception e) {
            model.addAttribute("allGiftPackages", new java.util.ArrayList<>());
        }
        return "admin/product-edit";
    }

    // 新增产品页面
    @GetMapping("/products/new")
    public String newProduct(Model model) {
        try {
            log.info("开始加载产品添加页面");
            
            model.addAttribute("product", new Product());
            
            // 获取产品分类
            try {
                List<String> categories = categoryService.getCategoriesByType(Category.CategoryType.PRODUCT_CATEGORY);
                model.addAttribute("allCategories", categories);
                log.info("成功获取产品分类: {}", categories.size());
            } catch (Exception e) {
                log.error("获取产品分类失败", e);
                model.addAttribute("allCategories", new java.util.ArrayList<String>());
            }
            
            // 获取品牌分类
            try {
                List<String> brands = categoryService.getCategoriesByType(Category.CategoryType.BRAND);
                model.addAttribute("brands", brands);
                log.info("成功获取品牌分类: {}", brands.size());
            } catch (Exception e) {
                log.error("获取品牌分类失败", e);
                model.addAttribute("brands", new java.util.ArrayList<String>());
            }
            
            // 获取调性分类
            try {
                List<String> tones = categoryService.getCategoriesByType(Category.CategoryType.TONE);
                model.addAttribute("tones", tones);
                log.info("成功获取调性分类: {}", tones.size());
            } catch (Exception e) {
                log.error("获取调性分类失败", e);
                model.addAttribute("tones", new java.util.ArrayList<String>());
            }
            
            // 赠品列表
            try {
                model.addAttribute("allGiftPackages", giftPackageRepository.findAll());
            } catch (Exception e2) {
                model.addAttribute("allGiftPackages", new java.util.ArrayList<>());
            }

            log.info("产品添加页面加载完成");
            return "admin/product-edit";

        } catch (Exception e) {
            log.error("产品添加页面加载失败", e);
            model.addAttribute("product", new Product());
            model.addAttribute("allCategories", new java.util.ArrayList<String>());
            model.addAttribute("brands", new java.util.ArrayList<String>());
            model.addAttribute("tones", new java.util.ArrayList<String>());
            model.addAttribute("allGiftPackages", new java.util.ArrayList<>());
            model.addAttribute("error", "页面加载失败: " + e.getMessage());
            return "admin/product-edit";
        }
    }



    // 保存产品信息
    @PostMapping("/products/new")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveProduct(@ModelAttribute Product product, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 确保规格数据字段不为null
            if (product.getSpecTypesData() == null || product.getSpecTypesData().trim().isEmpty()) {
                product.setSpecTypesData("[]");
            }
            if (product.getSpecValuesData() == null || product.getSpecValuesData().trim().isEmpty()) {
                product.setSpecValuesData("[]");
            }
            if (product.getPriceInventoryData() == null || product.getPriceInventoryData().trim().isEmpty()) {
                product.setPriceInventoryData("[]");
            }
            if (product.getMainImages() == null) {
                product.setMainImages("");
            }
            if (product.getImageUrl() == null) {
                product.setImageUrl("");
            }
            if (product.getDescription() == null) {
                product.setDescription("");
            }
            if (product.getSpecifications() == null) {
                product.setSpecifications("");
            }
            if (product.getTags() == null) {
                product.setTags("");
            }

            // 记录字段长度信息，以便排查数据过长问题
            // 处理赠品选择
            product.setGifts(buildGiftsJson(request));

            log.info("保存新产品 - 字段长度信息:");
            log.info("specTypesData: {} chars", product.getSpecTypesData() != null ? product.getSpecTypesData().length() : 0);
            log.info("specValuesData: {} chars", product.getSpecValuesData() != null ? product.getSpecValuesData().length() : 0);
            log.info("priceInventoryData: {} chars", product.getPriceInventoryData() != null ? product.getPriceInventoryData().length() : 0);
            log.info("mainImages: {} chars", product.getMainImages() != null ? product.getMainImages().length() : 0);
            log.info("imageUrl: {} chars", product.getImageUrl() != null ? product.getImageUrl().length() : 0);
            log.info("description: {} chars", product.getDescription() != null ? product.getDescription().length() : 0);
            log.info("specifications: {} chars", product.getSpecifications() != null ? product.getSpecifications().length() : 0);
            log.info("tags: {} chars", product.getTags() != null ? product.getTags().length() : 0);
            log.info("gifts: {} chars", product.getGifts() != null ? product.getGifts().length() : 0);

            // 过去这里对字段进行了截断，导致图片/HTML/规格JSON被裁剪无法回显。
            // 现已移除截断逻辑，依赖数据库 LONGTEXT 存储完整数据，并仅记录长度用于排查。

            // 新建保存走正式发布；发布前校验同状态重名
            product.setStatus("published");
            if (product.getName() != null && productService.existsByNameAndStatus(product.getName(), product.getStatus())) {
                response.put("success", false);
                response.put("message", "发布失败：已存在相同的产品");
                return ResponseEntity.badRequest().body(response);
            }
            Product savedProduct = productService.saveProduct(product);
            response.put("success", true);
            response.put("message", "产品创建成功！");
            response.put("productId", savedProduct.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("产品创建失败", e);
            // 提供更详细的错误信息
            String errorMessage = "产品创建失败: " + e.getMessage();
            if (e.getMessage() != null && e.getMessage().contains("Data truncation")) {
                // 提供更具体的错误提示，帮助用户定位问题
                if (e.getMessage().contains("main_images")) {
                    errorMessage = "产品创建失败: 主图数据过长，请减少图片数量或使用更短的图片URL";
                } else if (e.getMessage().contains("image_url")) {
                    errorMessage = "产品创建失败: 产品图片URL过长，请使用更短的图片URL";
                } else if (e.getMessage().contains("spec_types_data")) {
                    errorMessage = "产品创建失败: 规格类型数据过长，请减少规格类型数量";
                } else if (e.getMessage().contains("spec_values_data")) {
                    errorMessage = "产品创建失败: 规格值数据过长，请减少规格值数量";
                } else if (e.getMessage().contains("price_inventory_data")) {
                    errorMessage = "产品创建失败: 价格库存数据过长，请减少规格组合数量";
                } else if (e.getMessage().contains("description")) {
                    errorMessage = "产品创建失败: 产品描述过长，请缩短描述内容";
                } else if (e.getMessage().contains("specifications")) {
                    errorMessage = "产品创建失败: 规格参数过长，请缩短规格参数内容";
                } else {
                    errorMessage = "产品创建失败: 提交的数据过长，请减少图片数量或规格数量后重试";
                }
            }
            response.put("success", false);
            response.put("message", errorMessage);
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 保存新产品草稿
    @PostMapping("/products/new/draft")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveProductDraft(@ModelAttribute Product product, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 确保规格数据字段不为null
            if (product.getSpecTypesData() == null || product.getSpecTypesData().trim().isEmpty()) {
                product.setSpecTypesData("[]");
            }
            if (product.getSpecValuesData() == null || product.getSpecValuesData().trim().isEmpty()) {
                product.setSpecValuesData("[]");
            }
            if (product.getPriceInventoryData() == null || product.getPriceInventoryData().trim().isEmpty()) {
                product.setPriceInventoryData("[]");
            }
            if (product.getMainImages() == null) {
                product.setMainImages("");
            }
            if (product.getImageUrl() == null) {
                product.setImageUrl("");
            }
            if (product.getDescription() == null) {
                product.setDescription("");
            }
            if (product.getSpecifications() == null) {
                product.setSpecifications("");
            }
            if (product.getTags() == null) {
                product.setTags("");
            }

            // 设置状态为草稿
            product.setStatus("draft");
            
            // 设置创建时间
            product.setCreatedAt(java.time.LocalDateTime.now());
            product.setUpdatedAt(java.time.LocalDateTime.now());
            product.setGifts(buildGiftsJson(request));

            Product savedProduct = productService.saveProduct(product);
            response.put("success", true);
            response.put("message", "产品草稿保存成功！");
            response.put("productId", savedProduct.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("产品草稿保存失败", e);
            response.put("success", false);
            response.put("message", "产品草稿保存失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // 自定义编辑器处理价格范围字符串
        binder.registerCustomEditor(Double.class, "price", new CustomNumberEditor(Double.class, true) {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                if (text != null && text.contains("-")) {
                    // 处理价格范围，取第一个值
                    String[] parts = text.split("-");
                    if (parts.length > 0) {
                        super.setAsText(parts[0]);
                        return;
                    }
                }
                super.setAsText(text);
            }
        });
    }

    @PostMapping("/products/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateProduct(@PathVariable Long id,
            @Valid @ModelAttribute Product product,
            @RequestParam(value = "specTypesData", required = false) String specTypesDataParam,
            @RequestParam(value = "specValuesData", required = false) String specValuesDataParam,
            @RequestParam(value = "priceInventoryData", required = false) String priceInventoryDataParam,
            BindingResult bindingResult, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        // 检查是否有类型转换错误
        if (bindingResult.hasErrors()) {
            StringBuilder errorMessage = new StringBuilder();
            bindingResult.getAllErrors().forEach(error -> {
                errorMessage.append(error.getDefaultMessage()).append("; ");
            });
            response.put("success", false);
            response.put("message", errorMessage.toString());
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            // 读取数据库中的原对象，做“安全合并”，避免被空值覆盖
            Product existing = productService.getProductById(id);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "产品不存在: " + id);
                return ResponseEntity.badRequest().body(response);
            }
            // 规格JSON：以显式参数优先；否则用表单绑定；若为空则保留数据库原值（防止误清空）
            String typesJson = specTypesDataParam != null ? specTypesDataParam : product.getSpecTypesData();
            String valuesJson = specValuesDataParam != null ? specValuesDataParam : product.getSpecValuesData();
            String priceJson  = priceInventoryDataParam != null ? priceInventoryDataParam : product.getPriceInventoryData();
            if (typesJson == null || typesJson.trim().isEmpty()) {
                typesJson = existing.getSpecTypesData() != null ? existing.getSpecTypesData() : "[]";
            }
            if (valuesJson == null || valuesJson.trim().isEmpty()) {
                valuesJson = existing.getSpecValuesData() != null ? existing.getSpecValuesData() : "[]";
            }
            if (priceJson  == null || priceJson.trim().isEmpty())  {
                priceJson = existing.getPriceInventoryData() != null ? existing.getPriceInventoryData() : "[]";
            }

            // 合并到 existing
            existing.setSpecTypesData(typesJson);
            existing.setSpecValuesData(valuesJson);
            existing.setPriceInventoryData(priceJson);

            // 其余字段也以本次提交为准（若提交为 null 则保留原值）
            if (product.getName() != null) existing.setName(product.getName());
            existing.setPrice(product.getPrice());
            if (product.getOriginalPrice() != 0) existing.setOriginalPrice(product.getOriginalPrice());
            if (product.getDescription() != null) existing.setDescription(product.getDescription());
            if (product.getBriefDescription() != null) existing.setBriefDescription(product.getBriefDescription());
            if (product.getCategory() != null) existing.setCategory(product.getCategory());
            if (product.getModel() != null) existing.setModel(product.getModel());
            if (product.getKey() != null) existing.setKey(product.getKey());
            if (product.getMaterial() != null) existing.setMaterial(product.getMaterial());
            if (product.getFinish() != null) existing.setFinish(product.getFinish());
            if (product.getImageUrl() != null) existing.setImageUrl(product.getImageUrl());
            existing.setInStock(product.isInStock());
            existing.setStockQuantity(product.getStockQuantity());
            if (product.getBrand() != null) existing.setBrand(product.getBrand());
            existing.setFeatured(product.isFeatured());
            if (product.getTags() != null) existing.setTags(product.getTags());
            if (product.getSpecifications() != null) existing.setSpecifications(product.getSpecifications());
            if (product.getMainImages() != null) existing.setMainImages(product.getMainImages());
            if (product.getTargetAudience() != null) existing.setTargetAudience(product.getTargetAudience());

            // 记录字段长度信息，以便排查数据过长问题
            log.info("更新产品 - ID: {}, 字段长度信息:", id);
            log.info("specTypesData: {} chars", existing.getSpecTypesData() != null ? existing.getSpecTypesData().length() : 0);
            log.info("specValuesData: {} chars", existing.getSpecValuesData() != null ? existing.getSpecValuesData().length() : 0);
            log.info("priceInventoryData: {} chars", existing.getPriceInventoryData() != null ? existing.getPriceInventoryData().length() : 0);
            log.info("mainImages: {} chars", existing.getMainImages() != null ? existing.getMainImages().length() : 0);
            log.info("imageUrl: {} chars", existing.getImageUrl() != null ? existing.getImageUrl().length() : 0);
            log.info("description: {} chars", existing.getDescription() != null ? existing.getDescription().length() : 0);
            log.info("specifications: {} chars", existing.getSpecifications() != null ? existing.getSpecifications().length() : 0);

            // 过去的截断逻辑已移除，避免破坏已提交的数据。

            // 正式保存时将状态设置为已发布；发布前校验同状态重名（排除自身）
            existing.setStatus("published");
            if (existing.getName() != null && productService.existsByNameAndStatusAndIdNot(existing.getName(), "published", existing.getId())) {
                response.put("success", false);
                response.put("message", "发布失败：已存在同名已发布产品");
                return ResponseEntity.badRequest().body(response);
            }
            existing.setId(id);
            existing.setGifts(buildGiftsJson(request));
            // 保存时若数据库唯一约束冲突（同状态同名），返回更友好的提示
            Product savedProduct;
            try {
                savedProduct = productService.saveProduct(existing);
            } catch (Exception ex) {
                String msg = ex.getMessage() != null ? ex.getMessage() : "";
                if (msg.contains("uq_products_name_status") || msg.toLowerCase().contains("unique") || msg.toLowerCase().contains("duplicate")) {
                    response.put("success", false);
                    response.put("message", "发布失败：已存在同名已发布产品");
                    return ResponseEntity.badRequest().body(response);
                }
                throw ex;
            }
            response.put("success", true);
            response.put("message", "产品更新成功！");
            response.put("productId", savedProduct.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("产品更新失败", e);
            // 提供更详细的错误信息
            String errorMessage = "产品更新失败: " + e.getMessage();
            if (e.getMessage() != null && e.getMessage().contains("Data truncation")) {
                errorMessage = "产品更新失败: 提交的数据过长，请减少图片数量或规格数量后重试";
            }
            response.put("success", false);
            response.put("message", errorMessage);
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 保存产品草稿
    @PostMapping("/products/{id}/draft")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveProductDraft(@PathVariable Long id,
            @Valid @ModelAttribute Product product,
            @RequestParam(value = "specTypesData", required = false) String specTypesDataParam,
            @RequestParam(value = "specValuesData", required = false) String specValuesDataParam,
            @RequestParam(value = "priceInventoryData", required = false) String priceInventoryDataParam,
            BindingResult bindingResult, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 读取数据库中的原对象，做"安全合并"，避免被空值覆盖
            Product existing = productService.getProductById(id);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "产品不存在: " + id);
                return ResponseEntity.badRequest().body(response);
            }
            
            // 规格JSON：以显式参数优先；否则用表单绑定；为空则保留数据库原值（防止误清空）
            String typesJson = specTypesDataParam != null ? specTypesDataParam : product.getSpecTypesData();
            String valuesJson = specValuesDataParam != null ? specValuesDataParam : product.getSpecValuesData();
            String priceJson = priceInventoryDataParam != null ? priceInventoryDataParam : product.getPriceInventoryData();
            if (typesJson == null || typesJson.trim().isEmpty()) {
                typesJson = existing.getSpecTypesData() != null ? existing.getSpecTypesData() : "[]";
            }
            if (valuesJson == null || valuesJson.trim().isEmpty()) {
                valuesJson = existing.getSpecValuesData() != null ? existing.getSpecValuesData() : "[]";
            }
            if (priceJson == null || priceJson.trim().isEmpty()) {
                priceJson = existing.getPriceInventoryData() != null ? existing.getPriceInventoryData() : "[]";
            }

            // 合并到 existing
            existing.setSpecTypesData(typesJson);
            existing.setSpecValuesData(valuesJson);
            existing.setPriceInventoryData(priceJson);
            
            // 设置状态为草稿；草稿状态下也校验同名草稿不重复（排除自身）
            existing.setStatus("draft");
            if (existing.getName() != null && productService.existsByNameAndStatusAndIdNot(existing.getName(), "draft", existing.getId())) {
                response.put("success", false);
                response.put("message", "草稿保存失败：已存在同名草稿");
                return ResponseEntity.badRequest().body(response);
            }

            // 其余字段也以本次提交为准（若提交为 null 则保留原值）
            if (product.getName() != null) existing.setName(product.getName());
            if (product.getPrice() != 0) existing.setPrice(product.getPrice());
            if (product.getOriginalPrice() != 0) existing.setOriginalPrice(product.getOriginalPrice());
            if (product.getDescription() != null) existing.setDescription(product.getDescription());
            if (product.getBriefDescription() != null) existing.setBriefDescription(product.getBriefDescription());
            if (product.getCategory() != null) existing.setCategory(product.getCategory());
            if (product.getModel() != null) existing.setModel(product.getModel());
            if (product.getKey() != null) existing.setKey(product.getKey());
            if (product.getMaterial() != null) existing.setMaterial(product.getMaterial());
            if (product.getFinish() != null) existing.setFinish(product.getFinish());
            if (product.getImageUrl() != null) existing.setImageUrl(product.getImageUrl());
            if (product.getSpecifications() != null) existing.setSpecifications(product.getSpecifications());
            if (product.getBrand() != null) existing.setBrand(product.getBrand());
            if (product.getTags() != null) existing.setTags(product.getTags());
            if (product.getMainImages() != null) existing.setMainImages(product.getMainImages());
            if (product.getTargetAudience() != null) existing.setTargetAudience(product.getTargetAudience());

            // 更新库存相关字段
            existing.setInStock(product.isInStock());
            existing.setStockQuantity(product.getStockQuantity());
            existing.setFeatured(product.isFeatured());
            
            // 设置更新时间
            existing.setUpdatedAt(java.time.LocalDateTime.now());

            // 记录长度，便于排查偶发清空问题
            log.info("草稿保存 - ID: {}, specTypesData: {} chars, specValuesData: {} chars, priceInventoryData: {} chars",
                    id,
                    typesJson != null ? typesJson.length() : 0,
                    valuesJson != null ? valuesJson.length() : 0,
                    priceJson != null ? priceJson.length() : 0);

            existing.setGifts(buildGiftsJson(request));
            Product savedProduct = productService.saveProduct(existing);
            response.put("success", true);
            response.put("message", "产品草稿保存成功！");
            response.put("productId", savedProduct.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("产品草稿保存失败", e);
            response.put("success", false);
            response.put("message", "产品草稿保存失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 删除产品
    @PostMapping("/products/{id}/delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Product product = productService.getProductById(id);
            if (product == null) {
                response.put("success", false);
                response.put("message", "产品不存在");
                return ResponseEntity.badRequest().body(response);
            }

            productService.deleteProduct(id);
            response.put("success", true);
            response.put("message", "产品删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除产品失败", e);
            response.put("success", false);
            response.put("message", "删除产品失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 批量删除产品
    @PostMapping("/products/batch-delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchDelete(@RequestBody List<Long> ids) {
        Map<String, Object> response = new HashMap<>();
        try {
            for (Long id : ids) productService.deleteProduct(id);
            response.put("success", true);
            response.put("message", "已删除 " + ids.size() + " 个产品");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "批量删除失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    // 批量修改产品状态
    @PostMapping("/products/batch-status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchSetStatus(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Integer> rawIds = (List<Integer>) body.get("ids");
            String status = body.get("status").toString();
            int count = 0;
            for (Integer rawId : rawIds) {
                Long id = rawId.longValue();
                Product p = productService.getProductById(id);
                if (p != null) { p.setStatus(status); productService.saveProduct(p); count++; }
            }
            response.put("success", true);
            response.put("message", "已更新 " + count + " 个产品");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    // 更新产品特色状态
    @PostMapping("/products/{id}/featured")
    @ResponseBody
    public ResponseEntity<?> updateProductFeaturedStatus(@PathVariable Long id,
            @RequestParam boolean featured) {
        try {
            productService.updateProductFeaturedStatus(id, featured);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("更新产品特色状态失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // 订单管理页面


    // 用户管理页面
    @GetMapping("/users")
    public String adminUsers(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean isVip,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users;

        if (keyword != null && !keyword.trim().isEmpty()) {
            users = userService.searchUsers(keyword, pageable);
        } else if (role != null && !role.trim().isEmpty()) {
            users = userService.getUsersByRole(role, pageable);
        } else if (isVip != null) {
            users = userService.getUsersByVipStatus(isVip, pageable);
        } else if (isActive != null) {
            users = userService.getUsersByActiveStatus(isActive, pageable);
        } else {
            users = userService.getAllUsers(pageable);
        }

        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("totalItems", users.getTotalElements());
        model.addAttribute("role", role);
        model.addAttribute("isVip", isVip);
        model.addAttribute("isActive", isActive);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activePage", "users");

        return "admin/users";
    }

    // 用户详情页面
    @GetMapping("/users/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        userService.getUserById(id).ifPresent(user -> {
            model.addAttribute("user", user);
        });
        return "admin/user-detail";
    }

    // 用户编辑页面
    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id, Model model) {
        userService.getUserById(id).ifPresent(user -> {
            model.addAttribute("user", user);
        });
        return "admin/user-edit";
    }

    // 新增用户页面
    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-edit";
    }

    // 系统设置页面
    @GetMapping("/settings")
    public String adminSettings(Model model) {
        model.addAttribute("activePage", "settings");
        return "admin/settings";
    }

    // API接口 - 用户管理
    @PostMapping("/api/users")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            User createdUser = userService.createUser(user);
            response.put("success", true);
            response.put("message", "用户创建成功");
            response.put("user", createdUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "用户创建失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/api/users/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 先更新基本信息
            User user = new User();
            user.setId(id);
            user.setUsername((String) body.getOrDefault("username", ""));
            user.setEmail((String) body.getOrDefault("email", ""));
            user.setRole((String) body.getOrDefault("role", "ROLE_USER"));
            user.setRealName((String) body.getOrDefault("realName", null));
            user.setPhoneNumber((String) body.getOrDefault("phoneNumber", null));
            user.setIsVip(Boolean.parseBoolean(body.getOrDefault("isVip", "false").toString()));
            user.setVipLevel(Integer.parseInt(body.getOrDefault("vipLevel", "0").toString()));
            user.setIsActive(Boolean.parseBoolean(body.getOrDefault("isActive", "true").toString()));
            user.setPoints(Integer.parseInt(body.getOrDefault("points", "0").toString()));

            User updatedUser = userService.updateUser(user);

            // 如果提供了密码则单独更新
            String password = (String) body.get("password");
            if (password != null && !password.isEmpty() && password.length() >= 6) {
                userService.changePassword(id, password);
            }

            response.put("success", true);
            response.put("message", "用户更新成功");
            response.put("user", updatedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/api/users/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.deleteUser(id);
            response.put("success", true);
            response.put("message", "用户删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "用户删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 用户状态管理
    @PostMapping("/api/users/{id}/activate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> activateUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.activateUser(id);
            response.put("success", true);
            response.put("message", "用户激活成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "用户激活失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/{id}/deactivate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deactivateUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.deactivateUser(id);
            response.put("success", true);
            response.put("message", "用户停用成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "用户停用失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/{id}/toggle-status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.toggleUserStatus(id);
            response.put("success", true);
            response.put("message", "用户状态切换成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "用户状态切换失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 密码管理
    @PostMapping("/api/users/{id}/change-password")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> changePassword(@PathVariable Long id,
            @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String newPassword = request.get("newPassword");
            userService.changePassword(id, newPassword);
            response.put("success", true);
            response.put("message", "密码修改成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "密码修改失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/{id}/reset-password")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> resetPassword(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.resetPassword(id);
            response.put("success", true);
            response.put("message", "密码重置成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "密码重置失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // VIP管理
    @PostMapping("/api/users/{id}/upgrade-vip")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> upgradeToVip(@PathVariable Long id,
            @RequestParam(defaultValue = "1") int vipLevel) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.upgradeToVip(id, vipLevel);
            response.put("success", true);
            response.put("message", "VIP升级成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "VIP升级失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/{id}/downgrade-vip")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> downgradeFromVip(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.downgradeFromVip(id);
            response.put("success", true);
            response.put("message", "VIP降级成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "VIP降级失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 积分管理
    @PostMapping("/api/users/{id}/add-points")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addPoints(@PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer points = (Integer) request.get("points");
            userService.addPoints(id, points);
            response.put("success", true);
            response.put("message", "积分添加成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "积分添加失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/{id}/deduct-points")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deductPoints(@PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer points = (Integer) request.get("points");
            userService.deductPoints(id, points);
            response.put("success", true);
            response.put("message", "积分扣除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "积分扣除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 批量操作
    @PostMapping("/api/users/batch-activate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchActivateUsers(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) request.get("userIds");
            userService.activateUsers(userIds);
            response.put("success", true);
            response.put("message", "批量激活成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "批量激活失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/batch-deactivate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchDeactivateUsers(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) request.get("userIds");
            userService.deactivateUsers(userIds);
            response.put("success", true);
            response.put("message", "批量停用成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "批量停用失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/users/batch-delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchDeleteUsers(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) request.get("userIds");
            userService.deleteUsers(userIds);
            response.put("success", true);
            response.put("message", "批量删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "批量删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 统计信息
    @PostMapping("/api/users/batch-upgrade-vip")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchUpgradeVip(@RequestBody List<Long> userIds, @RequestParam(defaultValue = "1") int vipLevel) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.upgradeUsersToVip(userIds, vipLevel);
            response.put("success", true);
            response.put("message", "批量升级VIP成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/api/users/stats")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("success", true);
            response.put("totalUsers", userService.getTotalUserCount());
            response.put("activeUsers", userService.getActiveUserCount());
            response.put("vipUsers", userService.getVipUserCount());
            response.put("adminUsers", userService.getUserCountByRole("ROLE_ADMIN"));
            response.put("regularUsers", userService.getUserCountByRole("ROLE_USER"));
            response.put("totalRevenue", userService.getTotalRevenue());
            response.put("averageSpent", userService.getAverageSpent());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计信息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/upload-image")
    @ResponseBody
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        if (file.isEmpty()) {
            result.put("success", false);
            result.put("message", "文件为空");
            return result;
        }
        try {
            // 存储到 static/upload 目录
            String uploadDir = request.getServletContext().getRealPath("/upload/");
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File dest = new File(dir, filename);
            file.transferTo(dest);

            // 返回可访问的URL
            String url = request.getContextPath() + "/upload/" + filename;
            result.put("success", true);
            result.put("url", url);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "上传失败: " + e.getMessage());
        }
        return result;
    }

    // 从请求参数构建赠品JSON（套餐→展平items）
    @SuppressWarnings("unchecked")
    private String buildGiftsJson(HttpServletRequest request) {
        try {
            String[] giftIds = request.getParameterValues("giftIds");
            if (giftIds == null || giftIds.length == 0) {
                return null;
            }
            java.util.List<java.util.Map<String, Object>> allItems = new java.util.ArrayList<>();
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            for (String idStr : giftIds) {
                if (idStr == null || idStr.trim().isEmpty()) continue;
                try {
                    Long giftId = Long.valueOf(idStr.trim());
                    var opt = giftPackageRepository.findById(giftId);
                    if (opt.isPresent()) {
                        var pkg = opt.get();
                        String itemsJson = pkg.getItems();
                        if (itemsJson != null && !itemsJson.trim().isEmpty()) {
                            java.util.List<java.util.Map<String, Object>> items = mapper.readValue(itemsJson, List.class);
                            for (java.util.Map<String, Object> item : items) {
                                java.util.Map<String, Object> gift = new java.util.LinkedHashMap<>();
                                gift.put("name", item.get("name") != null ? item.get("name").toString() : "");
                                gift.put("image", item.get("image") != null ? item.get("image").toString() : "");
                                allItems.add(gift);
                            }
                        }
                    }
                } catch (NumberFormatException ignored) {}
            }
            if (allItems.isEmpty()) return null;
            return mapper.writeValueAsString(allItems);
        } catch (Exception e) {
            log.error("构建赠品JSON失败", e);
            return null;
        }
    }

    // ===== 翻译API配置 =====

    /** 获取翻译API配置 */
    @GetMapping("/api/translation-config")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTranslationConfig() {
        Map<String, Object> response = new HashMap<>();
        TranslationConfig config = translationConfigRepository.findFirstByEnabledTrue().orElse(null);
        if (config == null) {
            // 返回默认空配置
            response.put("success", true);
            response.put("config", Map.of(
                "apiType", "OPENAI",
                "apiUrl", "",
                "apiKey", "",
                "model", "gpt-4o-mini",
                "enabled", false
            ));
        } else {
            response.put("success", true);
            Map<String, Object> data = new HashMap<>();
            data.put("id", config.getId());
            data.put("apiType", config.getApiType());
            data.put("apiUrl", config.getApiUrl() != null ? config.getApiUrl() : "");
            data.put("apiKey", config.getApiKey() != null ? config.getApiKey() : "");
            data.put("model", config.getModel() != null ? config.getModel() : "gpt-4o-mini");
            data.put("enabled", config.isEnabled());
            response.put("config", data);
        }
        return ResponseEntity.ok(response);
    }

    /** 保存翻译API配置 */
    @PostMapping("/api/translation-config")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveTranslationConfig(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            TranslationConfig config = translationConfigRepository.findFirstByEnabledTrue().orElse(new TranslationConfig());
            // 如果有旧的非启用配置，也复用
            if (config.getId() == null) {
                List<TranslationConfig> all = translationConfigRepository.findAll();
                if (!all.isEmpty()) config = all.get(0);
            }

            if (body.containsKey("apiType")) config.setApiType(body.get("apiType").toString());
            if (body.containsKey("apiUrl")) config.setApiUrl(body.get("apiUrl").toString());
            if (body.containsKey("apiKey")) config.setApiKey(body.get("apiKey").toString());
            if (body.containsKey("model")) config.setModel(body.get("model").toString());
            if (body.containsKey("enabled")) config.setEnabled(Boolean.parseBoolean(body.get("enabled").toString()));

            translationConfigRepository.save(config);
            response.put("success", true);
            response.put("message", "翻译API配置保存成功");
        } catch (Exception e) {
            log.error("保存翻译API配置失败", e);
            response.put("success", false);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    /** 清除翻译缓存 */
    @PostMapping("/api/translation-config/clear-cache")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearTranslationCache() {
        Map<String, Object> response = new HashMap<>();
        try {
            long count = translationCacheRepository.count();
            translationCacheRepository.deleteAll();
            log.info("已清除 {} 条翻译缓存", count);
            response.put("success", true);
            response.put("message", "已清除 " + count + " 条翻译缓存");
        } catch (Exception e) {
            log.error("清除翻译缓存失败", e);
            response.put("success", false);
            response.put("message", "清除失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}