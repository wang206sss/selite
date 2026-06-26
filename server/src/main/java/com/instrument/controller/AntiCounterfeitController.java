package com.instrument.controller;

import com.instrument.entity.AntiCounterfeit;
import com.instrument.entity.Category;
import com.instrument.service.AntiCounterfeitService;
import com.instrument.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rollins-waimao/anti-counterfeit")
public class AntiCounterfeitController {

    private final AntiCounterfeitService antiCounterfeitService;
    private final CategoryService categoryService;

    @Autowired
    public AntiCounterfeitController(AntiCounterfeitService antiCounterfeitService, CategoryService categoryService) {
        this.antiCounterfeitService = antiCounterfeitService;
        this.categoryService = categoryService;
    }
    
    /**
      * 验证管体编码唯一性
      */
     @GetMapping("/check-code")
     @ResponseBody
     public Map<String, Boolean> checkCode(@RequestParam String code, @RequestParam(required = false) Long id) {
         boolean exists = antiCounterfeitService.isCodeExists(code, id);
         Map<String, Boolean> result = new HashMap<>();
         result.put("exists", exists);
         return result;
     }

    /**
     * 显示防伪管理页面
     */
    @GetMapping
    public String index(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer minQueries,
            @RequestParam(required = false) Integer maxQueries,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Map<String, Object> params = new HashMap<>();
        params.put("code", code);
        params.put("productName", productName);
        params.put("brand", brand);
        params.put("username", username);
        params.put("minQueries", minQueries);
        params.put("maxQueries", maxQueries);

        Page<AntiCounterfeit> antiCounterfeitPage = antiCounterfeitService.findWithFilters(params, pageable);
        
        // 为前端显示创建带有序号的列表，不修改数据库实际ID
        List<Map<String, Object>> displayList = new ArrayList<>();
        List<AntiCounterfeit> originalList = antiCounterfeitPage.getContent();
        
        // 计算起始序号：(当前页码 * 每页数量) + 1
        int startIndex = page * size + 1;
        
        for (int i = 0; i < originalList.size(); i++) {
            AntiCounterfeit item = originalList.get(i);
            Map<String, Object> displayItem = new HashMap<>();
            
            // 添加显示序号，确保连续
            displayItem.put("displayId", startIndex + i);
            // 保留原始ID用于操作
            displayItem.put("id", item.getId());
            // 添加其他需要显示的字段
            displayItem.put("createTime", item.getCreateTime());
            displayItem.put("code", item.getCode());
            displayItem.put("productName", item.getProductName());
            displayItem.put("username", item.getUsername());
            displayItem.put("brand", item.getBrand());
            displayItem.put("queryCount", item.getQueryCount());
            displayItem.put("status", item.getStatus());
            displayItem.put("remarks", item.getRemarks());
            
            displayList.add(displayItem);
        }

        model.addAttribute("antiCounterfeitList", displayList);
        model.addAttribute("totalItems", antiCounterfeitPage.getTotalElements());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", antiCounterfeitPage.getTotalPages());
        model.addAttribute("activePage", "anti-counterfeit");
        model.addAttribute("todayQueries", antiCounterfeitService.getTodayQueryCount());
        model.addAttribute("abnormalItems", antiCounterfeitService.getAbnormalItemCount());

        // 增长率统计
        long totalCount = antiCounterfeitService.getTotalCount();
        long lastMonthTotal = antiCounterfeitService.getLastMonthTotalCount();
        long yesterdayQueries = antiCounterfeitService.getYesterdayQueryCount();
        long lastWeekAbnormal = antiCounterfeitService.getLastWeekAbnormalCount();

        model.addAttribute("totalGrowth", lastMonthTotal > 0
            ? Math.round((totalCount - lastMonthTotal) * 100.0 / lastMonthTotal) : 0);
        model.addAttribute("todayGrowth", yesterdayQueries > 0
            ? Math.round((antiCounterfeitService.getTodayQueryCount() - yesterdayQueries) * 100.0 / yesterdayQueries) : 0);
        model.addAttribute("abnormalGrowth", lastWeekAbnormal > 0
            ? Math.round((antiCounterfeitService.getAbnormalItemCount() - lastWeekAbnormal) * 100.0 / lastWeekAbnormal) : 0);

        // 保留搜索条件用于回显
        model.addAttribute("searchParams", params);

        // 品牌列表 — 从产品分类中获取 BRAND 类型
        try {
            List<String> brands = categoryService.getCategoriesByType(Category.CategoryType.BRAND);
            model.addAttribute("brandList", brands);
        } catch (Exception e) {
            model.addAttribute("brandList", List.of());
        }

        return "admin/anti-counterfeit";
    }

    /**
     * 保存防伪数据（新增或更新）
     */
    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                      @RequestParam String code,
                      @RequestParam String productName,
                      @RequestParam String brand,
                      @RequestParam(required = false) String username,
                      @RequestParam(required = false) String queryCount,
                      @RequestParam(defaultValue = "NORMAL") String status,
                      @RequestParam(required = false) String remarks,
                      RedirectAttributes redirectAttributes) {
        try {
            // 手动验证必填字段
            if (code == null || code.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("message", "保存失败：防伪号不能为空");
                redirectAttributes.addFlashAttribute("messageType", "error");
                return "redirect:/rollins-waimao/anti-counterfeit";
            }
            
            if (productName == null || productName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("message", "保存失败：产品名称不能为空");
                redirectAttributes.addFlashAttribute("messageType", "error");
                return "redirect:/rollins-waimao/anti-counterfeit";
            }
            
            if (brand == null || brand.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("message", "保存失败：品牌不能为空");
                redirectAttributes.addFlashAttribute("messageType", "error");
                return "redirect:/rollins-waimao/anti-counterfeit";
            }
            
            // 创建对象并设置属性
            AntiCounterfeit antiCounterfeit = new AntiCounterfeit();
            antiCounterfeit.setId(id);
            antiCounterfeit.setCode(code.trim());
            antiCounterfeit.setProductName(productName.trim());
            antiCounterfeit.setBrand(brand.trim());
            
            // 设置可选字段
            if (username != null) {
                antiCounterfeit.setUsername(username.trim());
            }
            // 处理查询次数参数，确保能正确转换为整数
            Integer finalQueryCount = 0;
            if (queryCount != null && !queryCount.trim().isEmpty()) {
                try {
                    finalQueryCount = Integer.parseInt(queryCount.trim());
                    // 确保查询次数不为负数
                    if (finalQueryCount < 0) {
                        finalQueryCount = 0;
                    }
                } catch (NumberFormatException e) {
                    // 如果转换失败，默认设为0
                    finalQueryCount = 0;
                }
            }
            antiCounterfeit.setQueryCount(finalQueryCount);
            
            // 设置状态
            try {
                antiCounterfeit.setStatus(AntiCounterfeit.AntiCounterfeitStatus.valueOf(status));
            } catch (IllegalArgumentException e) {
                antiCounterfeit.setStatus(AntiCounterfeit.AntiCounterfeitStatus.NORMAL);
            }
            
            if (remarks != null) {
                antiCounterfeit.setRemarks(remarks.trim());
            }
            
            boolean isNew = antiCounterfeit.getId() == null;
            antiCounterfeitService.save(antiCounterfeit);
            redirectAttributes.addFlashAttribute("message", isNew ? "防伪数据添加成功！" : "防伪数据更新成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (IllegalArgumentException e) {
            // 针对管体编码重复的特殊处理
            if (e.getMessage().contains("管体编码已存在")) {
                redirectAttributes.addFlashAttribute("message", "保存失败：" + e.getMessage() + "，请修改管体编码后重试");
            } else {
                redirectAttributes.addFlashAttribute("message", "保存失败：" + e.getMessage());
            }
            redirectAttributes.addFlashAttribute("messageType", "error");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "操作失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/rollins-waimao/anti-counterfeit";
    }

    /**
     * 删除防伪数据
     */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            antiCounterfeitService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "防伪数据删除成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "删除失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/rollins-waimao/anti-counterfeit";
    }

    /**
     * 导出防伪数据
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response,
                      @RequestParam(required = false) String code,
                      @RequestParam(required = false) String productName,
                      @RequestParam(required = false) String brand,
                      @RequestParam(required = false) String username) throws IOException {
        Map<String, Object> params = new HashMap<>();
        params.put("code", code);
        params.put("productName", productName);
        params.put("brand", brand);
        params.put("username", username);
        antiCounterfeitService.exportData(response, params);
    }

    /**
     * 导入防伪数据
     */
    @PostMapping("/import")
    public String importData(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "请选择要上传的文件");
            redirectAttributes.addFlashAttribute("messageType", "error");
            return "redirect:/rollins-waimao/anti-counterfeit";
        }

        try {
            int importedCount = antiCounterfeitService.importData(file);
            redirectAttributes.addFlashAttribute("message", String.format("成功导入 %d 条数据", importedCount));
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "导入失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/rollins-waimao/anti-counterfeit";
    }

    /**
     * 获取数据详情（用于编辑）
     */
    @GetMapping("/get/{id}")
    @ResponseBody
    public AntiCounterfeit getById(@PathVariable Long id) {
        return antiCounterfeitService.findById(id);
    }
    
    /**
     * 验证防伪码（用于前端查询页面）
     */
    @GetMapping("/verify")
    @ResponseBody
    public Map<String, Object> verifyCode(@RequestParam String code) {
        try {
            return antiCounterfeitService.verifyAntiCounterfeitCode(code);
        } catch (Exception e) {
            // 异常处理，返回友好的错误信息
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("valid", false);
            errorResult.put("message", "服务器繁忙，请稍后重试");
            // 记录异常日志
            System.err.println("防伪码验证异常: " + e.getMessage());
            e.printStackTrace();
            return errorResult;
        }
    }
    
    /**
     * 批量删除
     */
    @PostMapping("/batch-delete")
    @ResponseBody
    public Map<String, Object> batchDelete(@RequestBody Map<String, List<Long>> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Long> ids = body.get("ids");
            if (ids == null || ids.isEmpty()) {
                result.put("success", false);
                result.put("message", "未选择任何数据");
                return result;
            }
            int count = 0;
            for (Long id : ids) {
                try { antiCounterfeitService.deleteById(id); count++; } catch (Exception ignored) {}
            }
            result.put("success", true);
            result.put("message", "已删除 " + count + " 条数据");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量删除失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 批量修改状态
     */
    @PostMapping("/batch-status")
    @ResponseBody
    public Map<String, Object> batchSetStatus(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Integer> rawIds = (List<Integer>) body.get("ids");
            String statusStr = (String) body.get("status");
            if (rawIds == null || rawIds.isEmpty() || statusStr == null) {
                result.put("success", false);
                result.put("message", "参数不完整");
                return result;
            }
            AntiCounterfeit.AntiCounterfeitStatus status = AntiCounterfeit.AntiCounterfeitStatus.valueOf(statusStr);
            int count = 0;
            for (Integer rawId : rawIds) {
                try {
                    AntiCounterfeit item = antiCounterfeitService.findById(rawId.longValue());
                    item.setStatus(status);
                    antiCounterfeitService.save(item);
                    count++;
                } catch (Exception ignored) {}
            }
            result.put("success", true);
            result.put("message", "已更新 " + count + " 条数据");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量操作失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 下载导入模板
     */
    @GetMapping("/download-template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        antiCounterfeitService.downloadTemplate(response);
    }
}