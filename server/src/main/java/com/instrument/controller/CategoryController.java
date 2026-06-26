package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.service.CategoryService;
import com.instrument.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/rollins-waimao/categories")
public class CategoryController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public CategoryController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    // 分类列表页面
    @GetMapping
    public String categoryList(Model model) {
        List<Category> categories = categoryService.getCategoryEntitiesByType(Category.CategoryType.PRODUCT_CATEGORY);
        model.addAttribute("categories", categories);
        model.addAttribute("activePage", "categories");
        return "admin/categories";
    }

    // 添加分类
    @PostMapping
    public String addCategory(@RequestParam String category,
                              @RequestParam(required = false, defaultValue = "") String code,
                              RedirectAttributes redirectAttributes) {
        try {
            productService.addCategory(category);
            // 如果有标识码，更新之
            if (!code.isBlank()) {
                categoryService.updateCode(category, code.trim(), Category.CategoryType.PRODUCT_CATEGORY);
            }
            redirectAttributes.addFlashAttribute("message", "分类添加成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类添加失败: " + e.getMessage());
        }
        return "redirect:/rollins-waimao/categories";
    }

    // 删除分类
    @PostMapping("/delete")
    public String deleteCategory(@RequestParam String category, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteCategory(category);
            redirectAttributes.addFlashAttribute("message", "分类删除成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类删除失败: " + e.getMessage());
        }
        return "redirect:/rollins-waimao/categories";
    }

    // 更新分类
    @PostMapping("/update")
    public String updateCategory(@RequestParam String oldCategory,
                                 @RequestParam String newCategory,
                                 @RequestParam(required = false, defaultValue = "") String newCode,
                                 RedirectAttributes redirectAttributes) {
        try {
            productService.updateCategory(oldCategory, newCategory);
            // 更新标识码
            if (!newCode.isBlank()) {
                categoryService.updateCode(newCategory, newCode.trim(), Category.CategoryType.PRODUCT_CATEGORY);
            }
            redirectAttributes.addFlashAttribute("message", "分类更新成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类更新失败: " + e.getMessage());
        }
        return "redirect:/rollins-waimao/categories";
    }

    // API接口 - 获取所有分类（返回 name + code）
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<Map<String, String>>> getAllCategoriesApi() {
        List<Category> categories = categoryService.getCategoryEntitiesByType(Category.CategoryType.PRODUCT_CATEGORY);
        List<Map<String, String>> result = categories.stream().map(c -> {
            Map<String, String> m = new HashMap<>();
            m.put("name", c.getName());
            m.put("code", c.getCode() != null ? c.getCode() : "");
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}