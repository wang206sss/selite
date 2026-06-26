package com.instrument.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.instrument.entity.Artist;
import com.instrument.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rollins-waimao/artist-videos")
public class ArtistVideoController {

    @Autowired
    private ArtistService artistService;

    private static final ObjectMapper mapper = new ObjectMapper();

    @GetMapping
    public String videoManagement(Model model) {
        model.addAttribute("artists", artistService.getVisibleArtists());
        model.addAttribute("activePage", "artists");
        return "admin/artist-videos";
    }

    @GetMapping("/api/{artistId}")
    @ResponseBody
    public Map<String, Object> getVideos(@PathVariable Long artistId) {
        try {
            Artist artist = artistService.findById(artistId);
            List<Map<String, Object>> videos = List.of();
            if (artist.getVideos() != null && !artist.getVideos().isEmpty()) {
                videos = mapper.readValue(artist.getVideos(), new TypeReference<List<Map<String, Object>>>() {});
            }
            return Map.of("success", true, "videos", videos);
        } catch (Exception e) {
            return Map.of("success", false, "videos", List.of());
        }
    }

    @PostMapping("/save/{artistId}")
    @ResponseBody
    public Map<String, Object> saveVideos(@PathVariable Long artistId, @RequestParam String videos) {
        try {
            Artist artist = artistService.findById(artistId);
            artist.setVideos(videos);
            artistService.save(artist);
            return Map.of("success", true, "message", "视频保存成功");
        } catch (Exception e) {
            return Map.of("success", false, "message", "保存失败: " + e.getMessage());
        }
    }
}
