package com.instrument.controller;

import com.instrument.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

    // 分类列表页面
    @GetMapping
    public String categoryList(Model model) {
        Set<String> categories = productService.getAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("activePage", "categories");
        return "admin/categories";
    }

    // 添加分类
    @PostMapping
    public String addCategory(@RequestParam String category, RedirectAttributes redirectAttributes) {
        try {
            productService.addCategory(category);
            redirectAttributes.addFlashAttribute("message", "分类添加成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类添加失败: " + e.getMessage());
        }
        return "redirect:/admin/categories";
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
        return "redirect:/admin/categories";
    }

    // 更新分类
    @PostMapping("/update")
    public String updateCategory(@RequestParam String oldCategory, @RequestParam String newCategory,
                                 RedirectAttributes redirectAttributes) {
        try {
            productService.updateCategory(oldCategory, newCategory);
            redirectAttributes.addFlashAttribute("message", "分类更新成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类更新失败: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // API接口 - 获取所有分类
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<Set<String>> getAllCategoriesApi() {
        Set<String> categories = productService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
}