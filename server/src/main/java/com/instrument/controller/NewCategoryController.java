package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import java.util.*;

@Controller
@RequestMapping("/rollins-waimao/new-categories")
public class NewCategoryController {

    private final CategoryService categoryService;

    public NewCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 分类列表 API（JSON）
    @GetMapping("/api/list")
    @ResponseBody
    public List<String> apiListCategories(@RequestParam String type) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type.toUpperCase());
            return categoryService.getCategoriesByType(categoryType);
        } catch (IllegalArgumentException e) {
            return Collections.emptyList();
        }
    }

    // 分类管理首页 - 显示所有类型的分类（返回实体以包含code）
    @GetMapping
    public String categoryManagement(Model model) {
        model.addAttribute("productCategories", categoryService.getCategoryEntitiesByType(Category.CategoryType.PRODUCT_CATEGORY));
        model.addAttribute("tones", categoryService.getCategoryEntitiesByType(Category.CategoryType.TONE));
        model.addAttribute("brands", categoryService.getCategoryEntitiesByType(Category.CategoryType.BRAND));
        model.addAttribute("targetAudiences", categoryService.getCategoryEntitiesByType(Category.CategoryType.TARGET_AUDIENCE));
        model.addAttribute("activePage", "new-categories");
        return "admin/new-categories";
    }

    // ===== 页面表单提交（重定向） =====
    @PostMapping("/add")
    public String addCategory(@RequestParam String name, @RequestParam String type,
                              @RequestParam(required = false, defaultValue = "") String code,
                              RedirectAttributes redirectAttributes) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.addCategory(name, "", code.isBlank() ? null : code.trim(), categoryType);
            redirectAttributes.addFlashAttribute("message", "分类添加成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类添加失败: " + e.getMessage());
        }
        return "redirect:/rollins-waimao/new-categories";
    }

    @PostMapping("/delete")
    public String deleteCategory(@RequestParam String name, @RequestParam String type, RedirectAttributes redirectAttributes) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.deleteCategory(name, categoryType);
            redirectAttributes.addFlashAttribute("message", "分类删除成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类删除失败: " + e.getMessage());
        }
        return "redirect:/rollins-waimao/new-categories";
    }

    // ===== AJAX API（返回 JSON，供产品管理 Tab 使用） =====
    @PostMapping("/api/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> apiAddCategory(@RequestParam String name, @RequestParam String type,
                                                               @RequestParam(required = false, defaultValue = "") String code) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.addCategory(name, "", code.isBlank() ? null : code.trim(), categoryType);
            result.put("success", true);
            result.put("message", "分类添加成功！");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> apiDeleteCategory(@RequestParam String name, @RequestParam String type) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.deleteCategory(name, categoryType);
            result.put("success", true);
            result.put("message", "删除成功！");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> apiUpdateCategory(@RequestParam String oldName, @RequestParam String newName,
                                                                  @RequestParam String type,
                                                                  @RequestParam(required = false, defaultValue = "") String newCode) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.updateCategory(oldName, newName, null, newCode.isBlank() ? null : newCode.trim(), categoryType);
            result.put("success", true);
            result.put("message", "更新成功！");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // 批量删除分类（JSON API）
    @PostMapping("/batch-delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchDelete(@RequestParam String type, @RequestBody List<String> names) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            int deleted = categoryService.deleteCategories(names, categoryType);
            result.put("success", true);
            result.put("deletedCount", deleted);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // 更新分类
    @PostMapping("/update")
    public String updateCategory(@RequestParam String oldName, @RequestParam String newName, @RequestParam String type,
                                 @RequestParam(required = false, defaultValue = "") String newCode,
                                 RedirectAttributes redirectAttributes) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.updateCategory(oldName, newName, null, newCode.isBlank() ? null : newCode.trim(), categoryType);
            redirectAttributes.addFlashAttribute("message", "分类更新成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类更新失败: " + e.getMessage());
        }
        return "redirect:/rollins-waimao/new-categories";
    }
}