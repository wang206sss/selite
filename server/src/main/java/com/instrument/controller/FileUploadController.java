package com.instrument.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 文件上传控制器，用于处理图片等文件的上传和访问
 */
@Controller
public class FileUploadController {

    // 文件存储位置
    private final Path fileStorageLocation;

    public FileUploadController() {
        // 设置文件存储目录为项目根目录下的uploaded_files文件夹
        this.fileStorageLocation = Paths.get("uploaded_files")
                .toAbsolutePath().normalize();

        try {
            // 创建目录（如果不存在）
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("无法创建文件存储目录.", ex);
        }
    }

    /**
     * 处理文件上传请求
     */
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        // 验证文件是否为空
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "请选择一个文件上传");
            return "redirect:/rollins-waimao/artists/new";
        }

        try {
            // 生成唯一文件名
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = StringUtils.getFilenameExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + "." + fileExtension;

            // 构建文件路径
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFilename);

            // 复制文件到目标位置
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // 返回文件访问URL
            String fileDownloadUri = "/uploads/" + uniqueFilename;

            redirectAttributes.addFlashAttribute("message", "文件上传成功");
            redirectAttributes.addFlashAttribute("fileDownloadUri", fileDownloadUri);

            return "redirect:/rollins-waimao/artists/new";
        } catch (IOException ex) {
            throw new RuntimeException("文件上传失败.", ex);
        }
    }

    /**
     * 提供上传文件的访问
     */
    @GetMapping("/uploads/**")
    public ResponseEntity<Resource> downloadFile(HttpServletRequest request) {
        try {
            // 获取完整的文件路径（去掉/uploads/前缀）
            String fullPath = request.getRequestURI().substring(9); // 9是/uploads/的长度
            
            // 构建文件路径
            Path resolvedPath = this.fileStorageLocation.resolve(fullPath).normalize();
            Resource resource = new UrlResource(resolvedPath.toUri());

            if (resource.exists()) {
                // 确定文件的MIME类型
                String contentType = Files.probeContentType(resolvedPath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException ex) {
            return ResponseEntity.notFound().build();
        } catch (IOException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 处理艺术家头像上传
     */
    @PostMapping("/rollins-waimao/artists/upload-avatar")
    @ResponseBody
    public String uploadArtistAvatar(@RequestParam("file") MultipartFile file) {
        // 验证文件是否为空
        if (file.isEmpty()) {
            return "{\"error\": \"请选择一个文件上传\"}";
        }

        try {
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return "{\"error\": \"只能上传图片文件\"}";
            }

            // 验证文件大小（限制为5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return "{\"error\": \"文件大小不能超过5MB\"}";
            }

            // 生成唯一文件名
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = StringUtils.getFilenameExtension(originalFilename);
            String uniqueFilename = "artist_" + UUID.randomUUID().toString() + "." + fileExtension;

            // 构建文件路径 - 保存到public子目录
            Path targetLocation = this.fileStorageLocation.resolve("public/" + uniqueFilename);

            // 确保public目录存在
            Files.createDirectories(targetLocation.getParent());

            // 复制文件到目标位置
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // 返回文件访问URL - 包含public前缀
            String fileDownloadUri = "/uploads/public/" + uniqueFilename;

            return "{\"success\": true, \"imageUrl\": \"" + fileDownloadUri + "\"}";
        } catch (IOException ex) {
            return "{\"error\": \"文件上传失败: " + ex.getMessage() + "\"}";
        }
    }
}