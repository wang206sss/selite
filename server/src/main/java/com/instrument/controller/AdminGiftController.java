package com.instrument.controller;

import com.instrument.entity.GiftPackage;
import com.instrument.repository.GiftPackageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/rollins-waimao/gifts")
public class AdminGiftController {

    private final GiftPackageRepository giftRepo;
    private static final String UPLOAD_DIR = "uploads/gifts/";

    public AdminGiftController(GiftPackageRepository giftRepo) {
        this.giftRepo = giftRepo;
    }

    // 赠品管理页面
    @GetMapping
    public String giftManagement(Model model) {
        model.addAttribute("gifts", giftRepo.findAll());
        model.addAttribute("activePage", "gifts");
        return "admin/gifts";
    }

    // API: 获取所有赠品套餐
    @GetMapping("/api/all")
    @ResponseBody
    public List<Map<String, Object>> getAllGifts() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (GiftPackage g : giftRepo.findAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", g.getId());
            item.put("name", g.getName());
            item.put("items", parseItems(g.getItems()));
            result.add(item);
        }
        return result;
    }

    // API: 上传赠品图片
    @PostMapping("/api/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (file.isEmpty()) {
                result.put("success", false);
                result.put("message", "文件为空");
                return ResponseEntity.badRequest().body(result);
            }

            // 创建日期目录
            String dateDir = LocalDate.now().toString();
            Path uploadPath = Paths.get(UPLOAD_DIR, dateDir);
            Files.createDirectories(uploadPath);

            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf('.'));
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            Path filePath = uploadPath.resolve(filename);

            // 保存文件
            file.transferTo(filePath.toFile());

            // 返回可访问URL
            String url = "/" + UPLOAD_DIR + dateDir + "/" + filename;
            result.put("success", true);
            result.put("url", url);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "上传失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // API: 保存赠品套餐
    @PostMapping("/api/save")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveGift(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Long id = body.containsKey("id") && body.get("id") != null && !body.get("id").toString().isEmpty()
                    ? Long.valueOf(body.get("id").toString()) : null;

            GiftPackage gift;
            if (id != null) {
                gift = giftRepo.findById(id).orElse(new GiftPackage());
            } else {
                gift = new GiftPackage();
            }

            gift.setName(body.get("name").toString());

            // 处理items（JSON数组）
            Object itemsObj = body.get("items");
            if (itemsObj != null) {
                gift.setItems(new ObjectMapper().writeValueAsString(itemsObj));
            }

            giftRepo.save(gift);

            result.put("success", true);
            result.put("message", "保存成功");
            result.put("id", gift.getId());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // API: 删除赠品套餐
    @PostMapping("/api/delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteGift(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Long id = Long.valueOf(body.get("id").toString());
            giftRepo.deleteById(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // 解析items JSON
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseItems(String itemsJson) {
        if (itemsJson == null || itemsJson.trim().isEmpty()) return new ArrayList<>();
        try {
            return new ObjectMapper().readValue(itemsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
