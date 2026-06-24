package com.instrument.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Map;
import java.util.TreeMap;

@RestController
public class DebugController {

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @GetMapping("/debug/mappings")
    public Map<String, Object> getAllMappings() {
        Map<RequestMappingInfo, HandlerMethod> mappings = handlerMapping.getHandlerMethods();
        Map<String, Object> result = new TreeMap<>();
        
        mappings.forEach((info, method) -> {
            String key = info.getPatternsCondition().getPatterns().iterator().next();
            Map<String, String> value = Map.of(
                "controller", method.getBeanType().getName(),
                "method", method.getMethod().getName()
            );
            result.put(key, value);
        });
        
        return result;
    }
}