package com.example.userservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter to extract or generate correlation ID for request tracking.
 * 
 * Extracts correlation ID from HTTP headers (X-Correlation-ID or X-Request-ID),
 * generates a new one if not present, and adds it to MDC for logging.
 * Also adds correlation ID to response headers.
 * 
 * Note: This filter is manually registered in SecurityConfig to ensure it runs
 * before security filters. Do not add @Component annotation.
 */
@Order(1)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private String correlationIdHeader = "X-Correlation-ID";

    /**
     * Sets the correlation ID header name.
     * 
     * @param correlationIdHeader the header name to use (default: X-Correlation-ID)
     */
    public void setCorrelationIdHeader(String correlationIdHeader) {
        this.correlationIdHeader = correlationIdHeader;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extract or generate correlation ID
            String correlationId = extractOrGenerateCorrelationId(request);
            
            // Add to MDC for logging
            MDC.put("correlationId", correlationId);
            
            // Add to response headers
            response.setHeader(correlationIdHeader, correlationId);
            
            // Continue filter chain
            filterChain.doFilter(request, response);
        } finally {
            // Clean up MDC after request
            MDC.clear();
        }
    }

    /**
     * Extracts correlation ID from request headers or generates a new one.
     *
     * @param request the HTTP request
     * @return correlation ID
     */
    private String extractOrGenerateCorrelationId(HttpServletRequest request) {
        // Try X-Correlation-ID first
        String correlationId = request.getHeader(correlationIdHeader);
        
        // Fallback to X-Request-ID
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = request.getHeader("X-Request-ID");
        }
        
        // Generate new correlation ID if not present
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        return correlationId;
    }
}

