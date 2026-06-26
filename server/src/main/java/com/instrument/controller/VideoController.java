package com.instrument.controller;

import com.instrument.entity.Video;
import com.instrument.service.VideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.util.*;

@Controller
public class VideoController {

    private final VideoService videoService;
    private final Path uploadDir = Paths.get("uploaded_files/videos");

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
        try { Files.createDirectories(uploadDir); } catch (IOException e) {}
    }

    // API: 获取所有视频
    @GetMapping("/rollins-waimao/videos/api/all")
    @ResponseBody
    public List<Video> apiAllVideos() {
        return videoService.findAll();
    }

    // 管理页面
    @GetMapping("/rollins-waimao/videos")
    public String adminVideos(Model model) {
        model.addAttribute("videos", videoService.findAll());
        model.addAttribute("activePage", "videos");
        return "admin/videos";
    }

    // 保存视频
    @PostMapping("/rollins-waimao/videos/save")
    @ResponseBody
    public Map<String, Object> saveVideo(@RequestParam(required = false) Long id,
                                          @RequestParam String title,
                                          @RequestParam(defaultValue = "") String performer,
                                          @RequestParam(defaultValue = "") String duration,
                                          @RequestParam(defaultValue = "0") Integer viewCount,
                                          @RequestParam(defaultValue = "0") Integer likeCount,
                                          @RequestParam(defaultValue = "0") Integer commentCount,
                                          @RequestParam(defaultValue = "0") Integer sortOrder,
                                          @RequestParam(defaultValue = "false") Boolean featured,
                                          @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
                                          @RequestParam(value = "thumbFile", required = false) MultipartFile thumbFile,
                                          @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile) {
        try {
            Video video;
            if (id != null) {
                video = videoService.findById(id).orElse(new Video());
            } else {
                video = new Video();
            }
            video.setTitle(title);
            video.setPerformer(performer);
            video.setDuration(duration);
            video.setViewCount(viewCount);
            video.setLikeCount(likeCount);
            video.setCommentCount(commentCount);
            video.setSortOrder(sortOrder);
            video.setFeatured(featured);

            if (videoFile != null && !videoFile.isEmpty()) {
                String fn = UUID.randomUUID() + "_" + videoFile.getOriginalFilename();
                Files.copy(videoFile.getInputStream(), uploadDir.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                video.setVideoUrl("/uploads/videos/" + fn);
            } else if (id != null) {
                // Keep existing URL on edit if no new file
                Video existing = videoService.findById(id).orElse(null);
                if (existing != null) video.setVideoUrl(existing.getVideoUrl());
            }
            if (thumbFile != null && !thumbFile.isEmpty()) {
                String fn = UUID.randomUUID() + "_" + thumbFile.getOriginalFilename();
                Files.copy(thumbFile.getInputStream(), uploadDir.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                video.setThumbnailUrl("/uploads/videos/" + fn);
            } else if (id != null) {
                Video existing = videoService.findById(id).orElse(null);
                if (existing != null) video.setThumbnailUrl(existing.getThumbnailUrl());
            }
            if (avatarFile != null && !avatarFile.isEmpty()) {
                String fn = UUID.randomUUID() + "_" + avatarFile.getOriginalFilename();
                Files.copy(avatarFile.getInputStream(), uploadDir.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                video.setPerformerAvatar("/uploads/videos/" + fn);
            } else if (id != null) {
                Video existing = videoService.findById(id).orElse(null);
                if (existing != null) video.setPerformerAvatar(existing.getPerformerAvatar());
            }
            videoService.save(video);
            return Map.of("success", true, "message", "保存成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/rollins-waimao/videos/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteVideo(@PathVariable Long id) {
        try { videoService.delete(id); return Map.of("success", true, "message", "已删除"); }
        catch (Exception e) { return Map.of("success", false, "message", e.getMessage()); }
    }

    @PostMapping("/rollins-waimao/videos/toggle-featured/{id}")
    @ResponseBody
    public Map<String, Object> toggleFeatured(@PathVariable Long id) {
        Video v = videoService.findById(id).orElse(null);
        if (v == null) return Map.of("success", false, "message", "不存在");
        v.setFeatured(!Boolean.TRUE.equals(v.getFeatured()));
        videoService.save(v);
        return Map.of("success", true, "message", v.getFeatured() ? "已设为主推" : "已取消主推");
    }
}
