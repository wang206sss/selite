package com.instrument.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 视频流控制器 - 解决中文文件名编码和 Range 请求问题
 * 浏览器播放视频需要：正确的 Content-Type + HTTP 206 Partial Content 支持
 */
@Controller
@RequestMapping("/api/video")
public class VideoStreamController {

    private static final Path VIDEO_DIR = Paths.get("uploaded_files/videos").toAbsolutePath().normalize();

    @GetMapping("/stream")
    public void streamVideo(@RequestParam("file") String filename,
                            HttpServletRequest request,
                            HttpServletResponse response) {
        try {
            // URL 解码文件名（处理中文等特殊字符）
            String decodedName = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            Path videoPath = VIDEO_DIR.resolve(decodedName).normalize();

            // 安全检查：确保文件在视频目录内
            if (!videoPath.startsWith(VIDEO_DIR)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            File videoFile = videoPath.toFile();
            if (!videoFile.exists() || !videoFile.isFile()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "视频文件不存在: " + decodedName);
                return;
            }

            long fileLength = videoFile.length();
            String rangeHeader = request.getHeader("Range");

            // 设置 MIME 类型
            String contentType = Files.probeContentType(videoPath);
            if (contentType == null) {
                // 根据扩展名推断
                String name = videoFile.getName().toLowerCase();
                if (name.endsWith(".mp4")) contentType = "video/mp4";
                else if (name.endsWith(".webm")) contentType = "video/webm";
                else if (name.endsWith(".ogg") || name.endsWith(".ogv")) contentType = "video/ogg";
                else if (name.endsWith(".mov")) contentType = "video/quicktime";
                else contentType = "application/octet-stream";
            }
            response.setContentType(contentType);

            if (rangeHeader == null || rangeHeader.isEmpty()) {
                // 无 Range 请求：返回完整文件
                response.setContentLengthLong(fileLength);
                response.setHeader("Accept-Ranges", "bytes");
                try (FileInputStream fis = new FileInputStream(videoFile);
                     OutputStream os = response.getOutputStream()) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    os.flush();
                }
            } else {
                // Range 请求：返回部分内容（206 Partial Content）
                long start;
                long end;
                String rangeValue = rangeHeader.replace("bytes=", "").trim();
                if (rangeValue.startsWith("-")) {
                    // 最后 N 字节: bytes=-500
                    long suffix = Long.parseLong(rangeValue.substring(1));
                    start = Math.max(fileLength - suffix, 0);
                    end = fileLength - 1;
                } else if (rangeValue.endsWith("-")) {
                    // 从某位置到末尾: bytes=500-
                    start = Long.parseLong(rangeValue.substring(0, rangeValue.length() - 1));
                    end = fileLength - 1;
                } else {
                    // 范围: bytes=500-999
                    String[] parts = rangeValue.split("-");
                    start = Long.parseLong(parts[0]);
                    end = parts.length > 1 ? Long.parseLong(parts[1]) : fileLength - 1;
                }

                // 验证范围
                if (start >= fileLength) {
                    response.setStatus(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
                    response.setHeader("Content-Range", "bytes */" + fileLength);
                    return;
                }
                end = Math.min(end, fileLength - 1);
                long contentLength = end - start + 1;

                response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
                response.setContentLengthLong(contentLength);
                response.setHeader("Accept-Ranges", "bytes");
                response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);

                try (RandomAccessFile raf = new RandomAccessFile(videoFile, "r")) {
                    raf.seek(start);
                    byte[] buffer = new byte[8192];
                    long remaining = contentLength;
                    OutputStream os = response.getOutputStream();
                    while (remaining > 0) {
                        int toRead = (int) Math.min(buffer.length, remaining);
                        int bytesRead = raf.read(buffer, 0, toRead);
                        if (bytesRead == -1) break;
                        os.write(buffer, 0, bytesRead);
                        remaining -= bytesRead;
                    }
                    os.flush();
                }
            }
        } catch (Exception e) {
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "视频流传输失败: " + e.getMessage());
            } catch (IOException ignored) {}
        }
    }

    /**
     * 图片服务 - 解决中文文件名编码问题
     * 为缩略图、头像等图片资源提供与视频流相同的编码支持
     */
    @GetMapping("/image")
    public void serveImage(@RequestParam("file") String filename,
                           HttpServletResponse response) {
        try {
            String decodedName = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            Path imagePath = VIDEO_DIR.resolve(decodedName).normalize();

            if (!imagePath.startsWith(VIDEO_DIR)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            File imageFile = imagePath.toFile();
            if (!imageFile.exists() || !imageFile.isFile()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String contentType = Files.probeContentType(imagePath);
            if (contentType == null) {
                String name = imageFile.getName().toLowerCase();
                if (name.endsWith(".jpg") || name.endsWith(".jpeg")) contentType = "image/jpeg";
                else if (name.endsWith(".png")) contentType = "image/png";
                else if (name.endsWith(".gif")) contentType = "image/gif";
                else if (name.endsWith(".webp")) contentType = "image/webp";
                else contentType = "application/octet-stream";
            }
            response.setContentType(contentType);
            response.setContentLengthLong(imageFile.length());
            response.setHeader("Cache-Control", "public, max-age=3600");

            try (FileInputStream fis = new FileInputStream(imageFile);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }
        } catch (Exception e) {
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            } catch (IOException ignored) {}
        }
    }
}
