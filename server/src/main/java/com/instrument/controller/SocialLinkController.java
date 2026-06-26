package com.instrument.controller;

import com.instrument.entity.SocialLink;
import com.instrument.service.SocialLinkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class SocialLinkController {

    private final SocialLinkService socialLinkService;

    public SocialLinkController(SocialLinkService socialLinkService) {
        this.socialLinkService = socialLinkService;
    }

    // 公开接口 — footer 和 contact 页面动态加载
    @GetMapping("/api/social-links")
    public ResponseEntity<List<SocialLink>> getPublicLinks() {
        return ResponseEntity.ok()
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Expires", "0")
                .body(socialLinkService.getVisible());
    }

    // === 管理后台接口 ===

    @GetMapping("/rollins-waimao/api/social-links")
    public List<SocialLink> getAll() {
        return socialLinkService.getAll();
    }

    @PostMapping("/rollins-waimao/api/social-links")
    public SocialLink create(@RequestBody SocialLink link) {
        return socialLinkService.save(link);
    }

    @PutMapping("/rollins-waimao/api/social-links/{id}")
    public SocialLink update(@PathVariable Long id, @RequestBody SocialLink link) {
        link.setId(id);
        return socialLinkService.save(link);
    }

    @DeleteMapping("/rollins-waimao/api/social-links/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        socialLinkService.delete(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/rollins-waimao/api/social-links/{id}/toggle")
    public ResponseEntity<?> toggle(@PathVariable Long id) {
        socialLinkService.toggleVisible(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/rollins-waimao/api/social-links/reorder")
    public ResponseEntity<?> reorder(@RequestBody List<Long> ids) {
        socialLinkService.updateOrder(ids);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
