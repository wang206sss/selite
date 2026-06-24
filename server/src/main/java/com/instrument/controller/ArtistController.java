package com.instrument.controller;

import com.instrument.entity.Artist;
import com.instrument.entity.Category;
import com.instrument.entity.Video;
import com.instrument.service.ArtistService;
import com.instrument.service.CategoryService;
import com.instrument.service.VideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ArtistController {

    private final ArtistService artistService;
    private final CategoryService categoryService;
    private final VideoService videoService;

    public ArtistController(ArtistService artistService, CategoryService categoryService, VideoService videoService) {
        this.artistService = artistService;
        this.categoryService = categoryService;
        this.videoService = videoService;
    }

    @GetMapping("/yishujia")
    public String yishujia(@RequestParam(required = false) String genre, Model model) {
        List<Artist> allArtists = artistService.getVisibleArtists();
        List<Artist> featuredArtists = artistService.getFeaturedArtists(3);

        // 全量返回艺术家，交给前端 JS 做丝滑筛选
        final String selectedGenre = (genre != null && !genre.trim().isEmpty()) ? genre.trim() : null;

        List<Map<String, Object>> simplifiedFeatured = createSimplifiedArtistList(featuredArtists);
        List<Map<String, Object>> simplifiedArtists = createSimplifiedArtistList(allArtists);

        model.addAttribute("featuredArtists", simplifiedFeatured);
        model.addAttribute("artists", simplifiedArtists);
        model.addAttribute("selectedGenre", selectedGenre);
        model.addAttribute("genres", categoryService.getCategoriesByType(Category.CategoryType.ARTIST_GENRE));
        // 构建风格数据列表（名称+封面+艺术家数量），供模板统一使用
        List<Map<String, Object>> genreList = new ArrayList<>();
        for (Category cat : categoryService.getCategoryEntitiesByType(Category.CategoryType.ARTIST_GENRE)) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", cat.getName());
            item.put("cover", cat.getDescription() != null && !cat.getDescription().isEmpty() ? cat.getDescription() : "https://picsum.photos/600/800");
            item.put("count", allArtists.stream().filter(a -> cat.getName().equals(a.getGenre())).count());
            genreList.add(item);
        }
        model.addAttribute("genreList", genreList);
        List<Video> allVideos = videoService.findAll();
        model.addAttribute("videos", allVideos);
        // 分离第一个主推视频，避免前台重复显示
        Video featuredVideo = allVideos.stream().filter(v -> Boolean.TRUE.equals(v.getFeatured())).findFirst().orElse(null);
        model.addAttribute("featuredVideo", featuredVideo);
        return "yishujia";
    }

    @GetMapping("/saxophone_artists")
    public String saxophoneArtists(Model model) {
        List<Artist> featured = artistService.getFeaturedArtists(3);
        List<Artist> artists = artistService.getVisibleArtists();

        // 为了解决ERR_INCOMPLETE_CHUNKED_ENCODING错误，创建简化的艺术家数据
        List<Map<String, Object>> simplifiedFeatured = createSimplifiedArtistList(featured);
        List<Map<String, Object>> simplifiedArtists = createSimplifiedArtistList(artists);

        model.addAttribute("featuredArtists", simplifiedFeatured);
        model.addAttribute("artists", simplifiedArtists);
        model.addAttribute("showFeaturedArtist", true);
        model.addAttribute("showAlbumSection", true);
        model.addAttribute("showTimeline", true);
        model.addAttribute("heroImageUrl", "https://picsum.photos/id/1076/1920/1080");
        model.addAttribute("heroTitle", "世界顶级萨克斯艺术家");
        model.addAttribute("heroSubtitle", "探索才华横溢的萨克斯演奏家们的音乐世界");
        return "saxophone_artists";
    }

    @GetMapping("/saxophone_artists/{id}")
    public String saxophoneArtistDetail(@PathVariable Long id, Model model) {
        Artist artist = artistService.findById(id);
        List<Artist> featured = artistService.getFeaturedArtists(3);
        List<Artist> artists = artistService.getVisibleArtists();

        // 为了解决ERR_INCOMPLETE_CHUNKED_ENCODING错误，创建简化的艺术家数据
        Map<String, Object> simplifiedArtist = createSimplifiedArtist(artist);
        List<Map<String, Object>> simplifiedFeatured = createSimplifiedArtistList(featured);
        List<Map<String, Object>> simplifiedArtists = createSimplifiedArtistList(artists);

        model.addAttribute("currentArtist", simplifiedArtist);
        model.addAttribute("featuredArtists", simplifiedFeatured);
        model.addAttribute("artists", simplifiedArtists);
        model.addAttribute("showFeaturedArtist", false);
        model.addAttribute("showAlbumSection", true);
        model.addAttribute("showTimeline", true);
        model.addAttribute("heroImageUrl", artist.getCoverImageUrl() != null ? artist.getCoverImageUrl() : "https://picsum.photos/id/1076/1920/1080");
        model.addAttribute("heroTitle", artist.getName());
        model.addAttribute("heroSubtitle", artist.getGenre() != null ? artist.getGenre() : "萨克斯艺术家");
        return "saxophone_artists";
    }

    @GetMapping("/artists-collection")
    public String artistCollection(Model model) {
        List<Artist> featuredArtists = artistService.getFeaturedArtists(6);
        List<Artist> artists = artistService.getVisibleArtists();
        
        // 为了解决ERR_INCOMPLETE_CHUNKED_ENCODING错误，创建简化的艺术家数据
        List<Map<String, Object>> simplifiedFeatured = createSimplifiedArtistList(featuredArtists);
        List<Map<String, Object>> simplifiedArtists = createSimplifiedArtistList(artists);
        
        model.addAttribute("featuredArtists", simplifiedFeatured);
        model.addAttribute("artists", simplifiedArtists);
        return "artists-collection";
    }
    
    /**
     * 创建简化的艺术家对象列表，只包含前端页面需要的字段
     */
    private List<Map<String, Object>> createSimplifiedArtistList(List<Artist> artists) {
        List<Map<String, Object>> simplifiedList = new ArrayList<>();
        for (Artist artist : artists) {
            simplifiedList.add(createSimplifiedArtist(artist));
        }
        return simplifiedList;
    }
    
    /**
     * 创建简化的艺术家对象，只包含前端页面需要的字段
     */
    private Map<String, Object> createSimplifiedArtist(Artist artist) {
        Map<String, Object> simplified = new HashMap<>();
        simplified.put("id", artist.getId());
        simplified.put("name", artist.getName());
        simplified.put("stageName", artist.getStageName());
        simplified.put("genre", artist.getGenre());
        simplified.put("activeYears", artist.getActiveYears());
        simplified.put("nationality", artist.getNationality());
        simplified.put("imageUrl", artist.getImageUrl());
        simplified.put("coverImageUrl", artist.getCoverImageUrl());
        simplified.put("visible", artist.getVisible());
        simplified.put("featured", artist.getFeatured());
        simplified.put("tags", artist.getTags()); // 添加tags属性，用于模板中的标签显示
        simplified.put("tagList", parseTags(artist.getTags())); // 预先拆分标签，避免模板中调用split
        simplified.put("biography", truncateString(artist.getBiography(), 200)); // 截断长文本
        simplified.put("achievements", truncateString(artist.getAchievements(), 150)); // 截断长文本
        simplified.put("representativeWorks", truncateString(artist.getRepresentativeWorks(), 150)); // 截断长文本
        simplified.put("growthExperience", artist.getGrowthExperience());
        simplified.put("hotAlbums", parseJsonArray(artist.getHotAlbums()));
        simplified.put("recentShows", parseJsonArray(artist.getRecentShows()));
        simplified.put("galleryImages", parseJsonArray(artist.getGalleryImages()));
        simplified.put("videos", parseJsonArray(artist.getVideos()));
        return simplified;
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private List<Map<String, Object>> parseJsonArray(String json) {
        if (json == null || json.trim().isEmpty()) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * 将以逗号分隔的标签字符串拆分为列表，供模板直接迭代
     */
    private List<String> parseTags(String tags) {
        if (tags == null || tags.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toList());
    }
    
    /**
     * 截断过长的文本字符串，避免响应过大
     */
    private String truncateString(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }
}