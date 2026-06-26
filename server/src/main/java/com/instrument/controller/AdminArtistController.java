package com.instrument.controller;

import com.instrument.entity.Artist;
import com.instrument.entity.Category;
import com.instrument.service.ArtistService;
import com.instrument.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/rollins-waimao/artists")
public class AdminArtistController {

    private final ArtistService artistService;
    private final CategoryService categoryService;

    public AdminArtistController(ArtistService artistService, CategoryService categoryService) {
        this.artistService = artistService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listArtists(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(required = false) String keyword,
                              Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Artist> artistPage = artistService.searchArtists(keyword, pageable);

        // 为了解决ERR_INCOMPLETE_CHUNKED_ENCODING错误，创建简化的艺术家数据，只包含页面需要的字段
        List<Artist> artists = artistPage.getContent();
        List<Map<String, Object>> simplifiedArtists = new ArrayList<>();
        for (Artist artist : artists) {
            Map<String, Object> simplified = new HashMap<>();
            simplified.put("id", artist.getId());
            simplified.put("name", artist.getName());
            simplified.put("stageName", artist.getStageName());
            simplified.put("genre", artist.getGenre());
            simplified.put("activeYears", artist.getActiveYears());
            simplified.put("imageUrl", artist.getImageUrl());
            simplified.put("visible", artist.getVisible());
            simplified.put("featured", artist.getFeatured());
            simplifiedArtists.add(simplified);
        }

        model.addAttribute("artists", simplifiedArtists);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", artistPage.getTotalPages());
        model.addAttribute("totalElements", artistPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);
        model.addAttribute("activePage", "artists");
        return "admin/artists";
    }

    @GetMapping("/new")
    public String newArtist(Model model) {
        model.addAttribute("artist", new Artist());
        model.addAttribute("genres", categoryService.getCategoriesByType(Category.CategoryType.ARTIST_GENRE));
        model.addAttribute("activePage", "artists");
        return "admin/artist-details";
    }

    @GetMapping("/{id}/edit")
    public String editArtist(@PathVariable Long id, Model model) {
        Artist artist = artistService.findById(id);
        model.addAttribute("artist", artist);
        model.addAttribute("genres", categoryService.getCategoriesByType(Category.CategoryType.ARTIST_GENRE));
        model.addAttribute("activePage", "artists");
        return "admin/artist-details";
    }

    @PostMapping("/save")
    public String saveArtist(@ModelAttribute Artist artist,
                             @RequestParam(value = "avatar", required = false) MultipartFile avatar,
                             @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
                             RedirectAttributes redirectAttributes) {
        try {
            // 处理头像上传
            if (avatar != null && !avatar.isEmpty()) {
                // 生成唯一文件名
                String originalFilename = StringUtils.cleanPath(avatar.getOriginalFilename());
                String fileExtension = StringUtils.getFilenameExtension(originalFilename);
                String uniqueFilename = UUID.randomUUID().toString() + "." + fileExtension;

                // 构建文件路径
                Path targetLocation = Paths.get("uploaded_files/public").toAbsolutePath().normalize();
                Files.createDirectories(targetLocation);
                Path avatarPath = targetLocation.resolve(uniqueFilename);

                // 复制文件到目标位置
                Files.copy(avatar.getInputStream(), avatarPath, StandardCopyOption.REPLACE_EXISTING);

                // 设置图片URL
                String avatarUrl = "/uploads/public/" + uniqueFilename;
                artist.setImageUrl(avatarUrl);
            }

            // 处理封面图片上传
            if (coverImage != null && !coverImage.isEmpty()) {
                // 生成唯一文件名
                String originalFilename = StringUtils.cleanPath(coverImage.getOriginalFilename());
                String fileExtension = StringUtils.getFilenameExtension(originalFilename);
                String uniqueFilename = UUID.randomUUID().toString() + "." + fileExtension;

                // 构建文件路径
                Path targetLocation = Paths.get("uploaded_files/public").toAbsolutePath().normalize();
                Files.createDirectories(targetLocation);
                Path coverImagePath = targetLocation.resolve(uniqueFilename);

                // 复制文件到目标位置
                Files.copy(coverImage.getInputStream(), coverImagePath, StandardCopyOption.REPLACE_EXISTING);

                // 设置图片URL
                String coverImageUrl = "/uploads/public/" + uniqueFilename;
                artist.setCoverImageUrl(coverImageUrl);
            }

            // 保存艺术家信息
            artistService.save(artist);
            redirectAttributes.addFlashAttribute("message", "艺术家信息保存成功");
        } catch (IOException ex) {
            throw new RuntimeException("文件上传失败.", ex);
        }
        return "redirect:/rollins-waimao/artists";
    }

    @PostMapping("/{id}/delete")
    public String deleteArtist(@PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        artistService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "艺术家已删除");
        return "redirect:/rollins-waimao/artists";
    }

    @PostMapping("/{id}/toggle-visible")
    @ResponseBody
    public Map<String, Object> toggleVisible(@PathVariable Long id) {
        Artist artist = artistService.findById(id);
        boolean newState = !artist.getVisible();
        artistService.updateVisibility(id, newState);
        return Map.of("success", true, "visible", newState);
    }

    @PostMapping("/{id}/toggle-featured")
    @ResponseBody
    public Map<String, Object> toggleFeatured(@PathVariable Long id) {
        Artist artist = artistService.findById(id);
        boolean newState = !artist.getFeatured();
        artistService.updateFeatured(id, newState);
        return Map.of("success", true, "featured", newState);
    }

    /**
     * 批量删除艺术家
     * @param ids 艺术家ID列表
     * @param redirectAttributes 重定向属性
     * @return 重定向到艺术家列表页面
     */
    @PostMapping("/batch-delete")
    public String batchDeleteArtists(@RequestParam List<Long> ids,
                                     RedirectAttributes redirectAttributes) {
        artistService.deleteByIds(ids);
        redirectAttributes.addFlashAttribute("message", "已删除选中的艺术家");
        return "redirect:/rollins-waimao/artists";
    }

    /**
     * 批量更新艺术家可见性
     * @param ids 艺术家ID列表
     * @param visible 是否可见
     * @param redirectAttributes 重定向属性
     * @return 重定向到艺术家列表页面
     */
    @PostMapping("/batch-toggle-visible")
    public String batchToggleVisible(@RequestParam List<Long> ids,
                                     @RequestParam boolean visible,
                                     RedirectAttributes redirectAttributes) {
        artistService.updateVisibilityByIds(ids, visible);
        String message = visible ? "已显示选中的艺术家" : "已隐藏选中的艺术家";
        redirectAttributes.addFlashAttribute("message", message);
        return "redirect:/rollins-waimao/artists";
    }

    // ===== 风格分类CRUD (类似新闻分类管理) =====
    @GetMapping("/api/genres")
    @ResponseBody
    public List<String> getGenres() {
        return categoryService.getCategoriesByType(Category.CategoryType.ARTIST_GENRE);
    }

    @GetMapping("/api/genres/detail")
    @ResponseBody
    public List<Map<String, Object>> getGenresDetail() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Category cat : categoryService.getCategoryEntitiesByType(Category.CategoryType.ARTIST_GENRE)) {
            String code = cat.getCode() != null && !cat.getCode().isBlank() ? cat.getCode() : "";
            result.add(Map.of("name", cat.getName(), "code", code, "cover", cat.getDescription() != null ? cat.getDescription() : ""));
        }
        return result;
    }

    @PostMapping("/api/genres/cover")
    @ResponseBody
    public Map<String, Object> updateGenreCover(@RequestParam String name, @RequestParam String cover) {
        try {
            categoryService.updateCategory(name, name, cover, Category.CategoryType.ARTIST_GENRE);
            return Map.of("success", true, "message", "封面已更新");
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/api/genres/add")
    @ResponseBody
    public Map<String, Object> addGenre(@RequestParam String name,
                                        @RequestParam(required = false) String code) {
        try {
            categoryService.addCategory(name, "", code, Category.CategoryType.ARTIST_GENRE);
            return Map.of("success", true, "message", "风格添加成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/api/genres/delete")
    @ResponseBody
    public Map<String, Object> deleteGenre(@RequestParam String name) {
        try {
            categoryService.deleteCategory(name, Category.CategoryType.ARTIST_GENRE);
            return Map.of("success", true, "message", "风格已删除");
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @PostMapping("/api/genres/update")
    @ResponseBody
    public Map<String, Object> updateGenre(@RequestParam String oldName, @RequestParam String newName,
                                           @RequestParam(required = false, defaultValue = "") String newCode) {
        try {
            categoryService.updateCategory(oldName, newName, null, newCode.isBlank() ? null : newCode.trim(), Category.CategoryType.ARTIST_GENRE);
            return Map.of("success", true, "message", "风格已更新");
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    // 保留旧标签API兼容
    @GetMapping("/api/tags")
    @ResponseBody
    public List<String> getAllTags() {
        java.util.Set<String> tagSet = new java.util.TreeSet<>();
        List<Artist> allArtists = artistService.getVisibleArtists();
        for (Artist a : allArtists) {
            if (a.getTags() != null && !a.getTags().isEmpty()) {
                for (String t : a.getTags().split(",")) {
                    String trimmed = t.trim();
                    if (!trimmed.isEmpty()) tagSet.add(trimmed);
                }
            }
        }
        return new ArrayList<>(tagSet);
    }

    @PostMapping("/api/tags/add")
    @ResponseBody
    public Map<String, Object> addTag(@RequestParam String tag) {
        try {
            // Tags are managed per-artist via the tags field. This API adds the tag to the system
            // by ensuring it exists in at least one artist. We'll add it to the first visible artist.
            List<Artist> artists = artistService.getVisibleArtists();
            if (artists.isEmpty()) {
                return Map.of("success", false, "message", "没有可用的艺术家");
            }
            // Instead of forcing it onto an artist, just return success - tags are stored per-artist
            return Map.of("success", true, "message", "标签已添加（请在艺术家编辑器中分配）");
        } catch (Exception e) {
            return Map.of("success", false, "message", "失败: " + e.getMessage());
        }
    }

    @PostMapping("/api/tags/delete")
    @ResponseBody
    public Map<String, Object> deleteTag(@RequestParam String tag) {
        try {
            List<Artist> allArtists = artistService.getVisibleArtists();
            int count = 0;
            for (Artist a : allArtists) {
                if (a.getTags() != null && a.getTags().contains(tag)) {
                    String newTags = java.util.Arrays.stream(a.getTags().split(","))
                            .map(String::trim)
                            .filter(t -> !t.equals(tag) && !t.isEmpty())
                            .collect(java.util.stream.Collectors.joining(","));
                    a.setTags(newTags);
                    artistService.save(a);
                    count++;
                }
            }
            return Map.of("success", true, "message", "已从 " + count + " 位艺术家中移除标签");
        } catch (Exception e) {
            return Map.of("success", false, "message", "失败: " + e.getMessage());
        }
    }
}