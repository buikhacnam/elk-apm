package com.example.orderservice.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.RetryConfig;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.propagation.TextMapSetter;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Configuration for WebClient and resilience patterns.
 * Includes OpenTelemetry trace context propagation and correlation ID propagation.
 */
@Configuration
public class WebClientConfig {

    /**
     * Creates a WebClient bean for HTTP communication with tracing and correlation ID support.
     * Spring Boot Micrometer Tracing automatically instruments WebClient, but we need to
     * ensure trace context is propagated in reactive chains.
     *
     * @return configured WebClient
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .filter(correlationIdFilter())
                .filter(traceContextFilter())
                .build();
    }

    /**
     * Filter to propagate correlation ID in outgoing requests.
     *
     * @return ExchangeFilterFunction for correlation ID propagation
     */
    private ExchangeFilterFunction correlationIdFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            String correlationId = MDC.get("correlationId");
            if (correlationId != null) {
                ClientRequest modifiedRequest = ClientRequest.from(clientRequest)
                        .header("X-Correlation-ID", correlationId)
                        .build();
                return Mono.just(modifiedRequest);
            }
            return Mono.just(clientRequest);
        });
    }

    /**
     * Filter to propagate trace context in outgoing requests.
     * Uses OpenTelemetry Context API to inject traceparent header.
     * Works with reactor's context propagation.
     *
     * @return ExchangeFilterFunction for trace context propagation
     */
    private ExchangeFilterFunction traceContextFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            return Mono.deferContextual(ctx -> {
                // Get OpenTelemetry context from reactor context or current thread
                Context otelContext = Context.current();
                Span span = Span.fromContext(otelContext);
                
                if (span.getSpanContext().isValid()) {
                    // Create a TextMapSetter for WebClient headers
                    TextMapSetter<ClientRequest.Builder> setter = (carrier, key, value) -> {
                        carrier.header(key, value);
                    };
                    
                    // Inject trace context into headers
                    ClientRequest.Builder requestBuilder = ClientRequest.from(clientRequest);
                    io.opentelemetry.context.propagation.ContextPropagators.create(
                        io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator.getInstance()
                    ).getTextMapPropagator().inject(otelContext, requestBuilder, setter);
                    
                    return Mono.just(requestBuilder.build());
                }
                
                return Mono.just(clientRequest);
            });
        });
    }

    /**
     * Circuit breaker configuration for user service calls.
     *
     * @return circuit breaker configuration
     */
    @Bean
    public CircuitBreakerConfig circuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .build();
    }

    /**
     * Retry configuration for user service calls.
     *
     * @return retry configuration
     */
    @Bean
    public RetryConfig retryConfig() {
        return RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofSeconds(1))
                .build();
    }
}