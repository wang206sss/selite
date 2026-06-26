package com.instrument.controller;

import com.instrument.entity.Artist;
import com.instrument.entity.Category;
import com.instrument.entity.SeoConfig;
import com.instrument.entity.Video;
import com.instrument.service.ArtistService;
import com.instrument.service.CategoryService;
import com.instrument.service.I18nService;
import com.instrument.service.SeoService;
import com.instrument.service.VideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ArtistController {

    private final ArtistService artistService;
    private final CategoryService categoryService;
    private final VideoService videoService;
    private final I18nService i18nService;
    private final MessageSource messageSource;
    private final SeoService seoService;

    /** 中文风格名 → i18n key 映射，用于前端多语言显示 */
    private static final Map<String, String> GENRE_I18N_KEYS = new LinkedHashMap<>();
    static {
        GENRE_I18N_KEYS.put("爵士风格", "artist.style_jazz");
        GENRE_I18N_KEYS.put("古典风格", "artist.style_classical");
        GENRE_I18N_KEYS.put("现代流行", "artist.style_modern");
        GENRE_I18N_KEYS.put("拉丁风格", "artist.style_latin");
    }

    public ArtistController(ArtistService artistService, CategoryService categoryService,
                            VideoService videoService, I18nService i18nService,
                            MessageSource messageSource, SeoService seoService) {
        this.artistService = artistService;
        this.categoryService = categoryService;
        this.videoService = videoService;
        this.i18nService = i18nService;
        this.messageSource = messageSource;
        this.seoService = seoService;
    }

    /** 根据当前语言翻译风格名称 */
    private String translateGenre(String chineseName) {
        String key = GENRE_I18N_KEYS.get(chineseName);
        if (key != null) {
            Locale locale = LocaleContextHolder.getLocale();
            return messageSource.getMessage(key, null, chineseName, locale);
        }
        return chineseName;
    }

    @GetMapping("/yishujia")
    public String yishujia(@RequestParam(required = false) String genre, Model model) {
        List<Artist> allArtists = artistService.getVisibleArtists();
        List<Artist> featuredArtists = artistService.getFeaturedArtists(3);

        // 多语言翻译
        String lang = i18nService.currentLang();
        i18nService.fillArtists(allArtists, lang);
        i18nService.fillArtists(featuredArtists, lang);

        // code→name 映射，URL 参数用 code
        Map<String, String> genreCodeToName = new LinkedHashMap<>();
        Map<String, String> genreNameToCode = new LinkedHashMap<>();
        List<Category> genreEntities = categoryService.getCategoryEntitiesByType(Category.CategoryType.ARTIST_GENRE);
        for (Category c : genreEntities) {
            String code = c.getCode() != null && !c.getCode().isBlank() ? c.getCode() : c.getName();
            genreCodeToName.put(code, c.getName());
            genreNameToCode.put(c.getName(), code);
        }
        model.addAttribute("genreNameToCode", genreNameToCode);

        // code→name 解析，用于 JS 筛选
        String selectedGenre = (genre != null && !genre.trim().isEmpty()) ? genre.trim() : null;
        String resolvedGenre = selectedGenre;
        if (selectedGenre != null && genreCodeToName.containsKey(selectedGenre)) {
            resolvedGenre = genreCodeToName.get(selectedGenre);
        }

        List<Map<String, Object>> simplifiedFeatured = createSimplifiedArtistList(featuredArtists);
        List<Map<String, Object>> simplifiedArtists = createSimplifiedArtistList(allArtists);

        // 风格名称翻译 — 保持原始中文名用于 JS 筛选，翻译名用于页面显示
        List<String> rawGenres = new ArrayList<>();
        for (Category c : genreEntities) rawGenres.add(c.getName());
        List<String> translatedGenres = new ArrayList<>();
        Map<String, String> genreDisplayMap = new LinkedHashMap<>(); // 中文→翻译
        for (String g : rawGenres) {
            String translated = translateGenre(g);
            translatedGenres.add(translated);
            genreDisplayMap.put(g, translated);
        }

        model.addAttribute("featuredArtists", simplifiedFeatured);
        model.addAttribute("artists", simplifiedArtists);
        model.addAttribute("selectedGenre", selectedGenre);
        model.addAttribute("resolvedGenre", resolvedGenre);
        model.addAttribute("genres", rawGenres);
        model.addAttribute("translatedGenres", translatedGenres);
        model.addAttribute("genreDisplay", genreDisplayMap);
        // 构建风格数据列表，code用于URL，name用于JS筛选
        List<Map<String, Object>> genreList = new ArrayList<>();
        for (Category cat : genreEntities) {
            Map<String, Object> item = new HashMap<>();
            String catCode = cat.getCode() != null && !cat.getCode().isBlank() ? cat.getCode() : cat.getName();
            item.put("code", catCode);
            item.put("name", cat.getName()); // 原始中文名，JS 筛选用
            item.put("displayName", genreDisplayMap.getOrDefault(cat.getName(), cat.getName())); // 翻译名，显示用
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

        // SEO
        setSeo(model, "yishujia", Map.of("genre", resolvedGenre != null ? resolvedGenre : ""));
        return "yishujia";
    }

    private void setSeo(Model model, String pagePath, Map<String, String> vars) {
        var cfg = seoService.findByPagePath(pagePath).orElse(null);
        if (cfg != null) {
            model.addAttribute("seoTitle", seoService.resolveAndTranslate(cfg.getTitleTemplate(), vars));
            model.addAttribute("seoDescription", seoService.resolveAndTranslate(cfg.getDescription() != null ? cfg.getDescription() : "", vars));
            model.addAttribute("seoKeywords", seoService.resolveAndTranslate(cfg.getKeywords() != null ? cfg.getKeywords() : "", vars));
            model.addAttribute("seoOgImage", "");
        }
    }

    @GetMapping("/saxophone_artists")
    public String saxophoneArtists(Model model) {
        List<Artist> featured = artistService.getFeaturedArtists(3);
        List<Artist> artists = artistService.getVisibleArtists();

        // 多语言翻译
        String lang = i18nService.currentLang();
        i18nService.fillArtists(artists, lang);
        i18nService.fillArtists(featured, lang);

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

        // 多语言翻译
        String lang = i18nService.currentLang();
        i18nService.fillArtist(artist, lang);
        i18nService.fillArtists(featured, lang);
        i18nService.fillArtists(artists, lang);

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
        // SEO
        Map<String, String> vars = new HashMap<>();
        vars.put("name", artist.getName() != null ? artist.getName() : "");
        vars.put("genre", artist.getGenre() != null ? artist.getGenre() : "");
        vars.put("nationality", artist.getNationality() != null ? artist.getNationality() : "");
        setSeo(model, "artist-detail", vars);
        model.addAttribute("seoOgImage", artist.getImageUrl() != null ? artist.getImageUrl() : "");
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