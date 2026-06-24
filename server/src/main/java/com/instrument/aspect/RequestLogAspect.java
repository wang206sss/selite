package com.instrument.aspect;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class RequestLogAspect {
    private static final Logger logger = LoggerFactory.getLogger(RequestLogAspect.class);

    // 定义切入点：拦截所有Controller层方法
    @Pointcut("execution(* com.instrument.controller.*.*(..))")
    public void requestLogPointcut() {}

    // 环绕通知：记录请求和响应信息
    @Around("requestLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        // 记录请求信息
        logger.info("Request: {} {} | IP: {} | Method: {}",
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr(),
                joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());

        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            // 记录响应信息
            logger.info("Response: {}ms | Status: Success", System.currentTimeMillis() - startTime);
            return result;
        } catch (Exception e) {
            // 记录异常信息
            logger.error("Response: {}ms | Status: Error | Message: {}",
                    System.currentTimeMillis() - startTime,
                    e.getMessage());
            throw e;
        }
    }
}