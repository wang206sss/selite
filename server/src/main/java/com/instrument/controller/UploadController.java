package com.instrument.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/rollins-waimao")
public class UploadController {
    private static final Logger log = LoggerFactory.getLogger(UploadController.class);

    @Value("${app.upload.base-dir:uploads}")
    private String uploadBaseDir;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        log.info("收到上传请求，文件名: {}, 大小: {} bytes", 
                file.getOriginalFilename(), file.getSize());
        Map<String, Object> resp = new HashMap<>();
        if (file == null || file.isEmpty()) {
            log.warn("上传文件为空");
            resp.put("success", false);
            resp.put("message", "文件为空");
            return ResponseEntity.badRequest().body(resp);
        }

        try {
            String contentType = file.getContentType() != null ? file.getContentType() : "";
            String topType;
            if (contentType.startsWith("image/")) {
                topType = "images";
            } else if (contentType.startsWith("audio/")) {
                topType = "audio";
            } else if (contentType.startsWith("video/")) {
                topType = "video";
            } else {
                topType = "files"; // 其他类型
            }

            // 按日期分目录：/images/2025-09-26/
            String dateDir = LocalDate.now().toString();
            Path targetDir = Paths.get(uploadBaseDir, "admin", topType, dateDir);
            Files.createDirectories(targetDir);

            // 生成安全文件名：uuid + 原始后缀
            String original = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");
            String ext = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0 && dot < original.length() - 1) {
                ext = original.substring(dot);
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            Path saved = targetDir.resolve(filename);
            Files.copy(file.getInputStream(), saved);

            String url = "/uploads/rollins-waimao/" + topType + "/" + dateDir + "/" + filename;
            log.info("文件上传成功，保存路径: {}, 访问URL: {}", saved.toString(), url);
            resp.put("success", true);
            resp.put("url", url);
            resp.put("type", topType);
            return ResponseEntity.ok(resp);
        } catch (IOException e) {
            log.error("上传失败", e);
            resp.put("success", false);
            resp.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(resp);
        }
    }
}


