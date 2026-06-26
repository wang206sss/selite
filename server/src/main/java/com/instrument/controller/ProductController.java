package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.entity.Product;
import com.instrument.service.CategoryService;
import com.instrument.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/rollins-waimao/product-management")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 产品列表页面
    @GetMapping
    public String productList(Model model,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "all") String category,
                              @RequestParam(defaultValue = "id") String sortBy,
                              @RequestParam(defaultValue = "asc") String sortDir,
                              @RequestParam(required = false) String keyword) {
        Sort sort = Sort.by("asc".equals(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productsPage;

        // 根据筛选条件查询产品
        if (keyword != null && !keyword.isEmpty()) {
            productsPage = productService.searchProducts(keyword, pageable);
        } else if (!"all".equals(category)) {
            productsPage = productService.getProductsByCategory(category, pageable);
        } else {
            productsPage = productService.getAllProducts(pageable);
        }

        model.addAttribute("products", productsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productsPage.getTotalPages());
        model.addAttribute("totalProducts", productsPage.getTotalElements());
        model.addAttribute("categoryFilter", category);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activePage", "products");
        model.addAttribute("categories", productService.getAllCategories());

        return "admin/products";
    }

    // 产品详情页面
    @GetMapping("/view/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);

        if (product != null) {
            model.addAttribute("product", product);
            return "admin/product-detail";
        } else {
            return "404";
        }
    }

    // 产品API - 获取所有产品
    @GetMapping("/api")
    @ResponseBody
    public List<Product> getAllProducts(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productService.getAllProducts(pageable).getContent();
    }

    // 产品API - 获取单个产品
    @GetMapping("/api/{id}")
    @ResponseBody
    public Product getProduct(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // 产品API - 创建产品
    @PostMapping("/api")
    @ResponseBody
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }

    // 产品API - 删除产品
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    // API接口 - 更新产品
    @PutMapping("/api/{id}")
    @ResponseBody
    public Product updateProductApi(@PathVariable Long id, @Valid @RequestBody Product product) {
        product.setId(id);
        return productService.saveProduct(product);
    }

    // 产品编辑页面
    @GetMapping("/edit/{id}")
    public String productEdit(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);

        if (product != null) {
            model.addAttribute("product", product);
            model.addAttribute("categories", productService.getAllCategories());
            return "admin/product-edit";
        } else {
            return "404";
        }
    }

    // 保存编辑的产品
    @PostMapping("/edit/{id}")
    public String saveEditedProduct(@PathVariable Long id,
                                    @ModelAttribute Product product,
                                    RedirectAttributes redirectAttributes) {
        product.setId(id);
        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("message", "产品更新成功！");
        return "redirect:/rollins-waimao/product-management/view/" + id;
    }

    // 新增产品页面
    @GetMapping("/new")
    public String productNew(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/product-new";
    }

    // 保存新增的产品
    @PostMapping("/new")
    public String saveNewProduct(@ModelAttribute Product product,
                                 RedirectAttributes redirectAttributes) {
        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("message", "产品创建成功！");
        return "redirect:/rollins-waimao/product-management";
    }

    // 删除产品
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("message", "产品删除成功！");
        return "redirect:/rollins-waimao/product-management";
    }

    // 特色产品管理页面
    @GetMapping("/featured")
    public String featuredProducts(Model model) {
        List<Product> featuredProducts = productService.getFeaturedProducts();
        List<Product> allProducts = productService.getAllProducts();

        model.addAttribute("featuredProducts", featuredProducts);
        model.addAttribute("allProducts", allProducts);
        model.addAttribute("activePage", "featured");

        return "admin/featured-products";
    }

    // 添加特色产品
    @PostMapping("/featured/add/{id}")
    public String addFeaturedProduct(@PathVariable Long id,
                                     RedirectAttributes redirectAttributes) {
        productService.updateProductFeaturedStatus(id, true);
        redirectAttributes.addFlashAttribute("message", "产品已添加到特色产品！");
        return "redirect:/rollins-waimao/product-management/featured";
    }

    // 移除特色产品
    @PostMapping("/featured/remove/{id}")
    public String removeFeaturedProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.updateProductFeaturedStatus(id, false);
        redirectAttributes.addFlashAttribute("message", "产品已从特色产品移除！");
        return "redirect:/rollins-waimao/product-management/featured";
    }

}