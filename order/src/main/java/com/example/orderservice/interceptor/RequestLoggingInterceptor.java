package com.example.orderservice.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

/**
 * Interceptor to log HTTP requests and responses with correlation ID and duration.
 * 
 * Logs:
 * - Request method, URI, headers (sanitized)
 * - Response status
 * - Request duration
 * - Correlation ID from MDC
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
    private static final String START_TIME_ATTRIBUTE = "startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long startTime = System.currentTimeMillis();
        request.setAttribute(START_TIME_ATTRIBUTE, startTime);
        
        String correlationId = MDC.get("correlationId");
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
            MDC.put("correlationId", correlationId);
        }
        
        logger.info("Incoming request: method={}, uri={}, correlationId={}", 
                request.getMethod(), 
                request.getRequestURI(),
                correlationId);
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, 
                                HttpServletResponse response, 
                                Object handler, 
                                Exception ex) {
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            String correlationId = MDC.get("correlationId");
            
            if (ex != null) {
                logger.error("Request completed with error: method={}, uri={}, status={}, duration={}ms, correlationId={}, error={}", 
                        request.getMethod(),
                        request.getRequestURI(),
                        response.getStatus(),
                        duration,
                        correlationId,
                        ex.getMessage(),
                        ex);
            } else {
                logger.info("Request completed: method={}, uri={}, status={}, duration={}ms, correlationId={}", 
                        request.getMethod(),
                        request.getRequestURI(),
                        response.getStatus(),
                        duration,
                        correlationId);
            }
        }
    }
}

