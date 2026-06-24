package com.instrument.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * IP限流切面
 */
@Aspect
@Component
public class RateLimitAspect {

    // 存储IP访问记录，key: IP地址, value: 访问时间列表
    private final Map<String, Map<String, Object>> ipAccessMap = new HashMap<>();
    
    // 限制次数：2分钟内最多5次
    private static final int LIMIT_COUNT = 5;
    // 限制时间：2分钟
    private static final long LIMIT_TIME = TimeUnit.MINUTES.toMillis(2);

    @Around("execution(* com.instrument.controller.AntiCounterfeitController.verifyCode(..))")
    public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取请求IP
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String ip = request.getRemoteAddr();
        
        // 清理过期记录
        cleanupExpiredRecords();
        
        // 获取当前IP的访问记录
        Map<String, Object> ipRecord = ipAccessMap.computeIfAbsent(ip, k -> new HashMap<>());
        
        // 获取当前IP的访问次数
        Integer count = (Integer) ipRecord.getOrDefault("count", 0);
        
        // 如果超过限制次数，返回错误
        if (count >= LIMIT_COUNT) {
            Map<String, Object> result = new HashMap<>();
            result.put("valid", false);
            result.put("message", "服务器忙，请稍后重试。");
            return result;
        }
        
        // 增加访问次数
        ipRecord.put("count", count + 1);
        ipRecord.put("lastAccessTime", System.currentTimeMillis());
        
        // 继续执行方法
        return joinPoint.proceed();
    }
    
    /**
     * 清理过期记录
     */
    private void cleanupExpiredRecords() {
        long currentTime = System.currentTimeMillis();
        ipAccessMap.entrySet().removeIf(entry -> {
            Map<String, Object> ipRecord = entry.getValue();
            long lastAccessTime = (Long) ipRecord.getOrDefault("lastAccessTime", 0L);
            // 如果最后访问时间超过限制时间，清理记录
            if (currentTime - lastAccessTime > LIMIT_TIME) {
                return true;
            }
            return false;
        });
    }
}