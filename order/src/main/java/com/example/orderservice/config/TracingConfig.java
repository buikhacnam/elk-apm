package com.example.orderservice.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.sdk.autoconfigure.AutoConfiguredOpenTelemetrySdk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration for distributed tracing using OpenTelemetry.
 * 
 * Uses OpenTelemetry SDK autoconfigure extension with Spring properties.
 * 
 * Configuration properties:
 * - otel.service.name
 * - otel.exporter.otlp.endpoint
 * - otel.traces.sampler
 */
@Configuration
public class TracingConfig {

    private static final Logger log = LoggerFactory.getLogger(TracingConfig.class);

    @Value("${otel.service.name:order-service}")
    private String serviceName;

    @Value("${otel.exporter.otlp.endpoint:http://localhost:8200}")
    private String otlpEndpoint;

    @Value("${otel.traces.sampler:always_on}")
    private String tracesSampler;

    /**
     * Creates OpenTelemetry instance using autoconfigure.
     * Explicitly provides Spring properties as configuration.
     *
     * @return configured OpenTelemetry instance
     */
    @Bean
    public OpenTelemetry openTelemetry() {
        log.info("🔍 Initializing OpenTelemetry SDK...");
        log.info("  Service Name: {}", serviceName);
        log.info("  OTLP Endpoint: {}", otlpEndpoint);
        log.info("  Traces Sampler: {}", tracesSampler);
        
        // Build configuration map from Spring properties
        Map<String, String> config = new HashMap<>();
        config.put("otel.service.name", serviceName);
        config.put("otel.exporter.otlp.endpoint", otlpEndpoint);
        config.put("otel.exporter.otlp.protocol", "http/protobuf");  // Use HTTP, not gRPC
        config.put("otel.traces.exporter", "otlp");
        config.put("otel.metrics.exporter", "none");
        config.put("otel.logs.exporter", "none");
        config.put("otel.traces.sampler", tracesSampler);

        OpenTelemetry openTelemetry = AutoConfiguredOpenTelemetrySdk.builder()
                .addPropertiesSupplier(() -> config)
                .build()
                .getOpenTelemetrySdk();
        
        // Register globally so Micrometer Tracing can use it
        io.opentelemetry.api.GlobalOpenTelemetry.set(openTelemetry);
        
        log.info("✅ OpenTelemetry SDK initialized and registered globally!");
        return openTelemetry;
    }
}
