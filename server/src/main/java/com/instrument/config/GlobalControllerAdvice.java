package com.instrument.config;

import com.instrument.service.SocialLinkService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final SocialLinkService socialLinkService;

    public GlobalControllerAdvice(SocialLinkService socialLinkService) {
        this.socialLinkService = socialLinkService;
    }

    @ModelAttribute("socialLinks")
    public Object socialLinks() {
        return socialLinkService.getVisible();
    }
}
