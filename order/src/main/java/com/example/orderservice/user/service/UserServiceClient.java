package com.example.orderservice.user.service;

import com.example.orderservice.user.dto.UserResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

/**
 * Client service for communicating with the user service.
 * Handles user verification for order creation.
 */
@Service
public class UserServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceClient.class);

    private final WebClient webClient;
    private final String userServiceUrl;

    /**
     * Constructor.
     *
     * @param webClient the web client
     * @param userServiceUrl the user service URL
     */
    public UserServiceClient(WebClient webClient, @Value("${user.service.url:http://localhost:8081}") String userServiceUrl) {
        this.webClient = webClient;
        this.userServiceUrl = userServiceUrl;
    }

    /**
     * Verifies if a user exists by customer ID.
     * Uses circuit breaker and retry patterns for resilience.
     *
     * @param customerId the customer ID to verify
     * @return true if user exists, false otherwise
     */
    @CircuitBreaker(name = "user-service", fallbackMethod = "verifyUserExistsFallback")
    @Retry(name = "user-service")
    public boolean verifyUserExists(UUID customerId) {
        try {
            logger.info("Verifying user existence for customer ID: {}", customerId);
            
            UserResponse userResponse = webClient
                    .get()
                    .uri(userServiceUrl + "/api/v1/users/{userId}", customerId)
                    .header("Authorization", getCurrentAuthorizationHeader())
                    .retrieve()
                    .bodyToMono(UserResponse.class)
                    .block();

            boolean exists = userResponse != null && userResponse.getId() != null;
            logger.info("User verification result for customer ID {}: {}", customerId, exists);
            return exists;

        } catch (WebClientResponseException.NotFound e) {
            logger.warn("User not found for customer ID: {}", customerId);
            return false;
        } catch (Exception e) {
            logger.error("Error verifying user existence for customer ID {}: {}", customerId, e.getMessage());
            throw e;
        }
    }

    /**
     * Gets user information by customer ID.
     * Uses circuit breaker and retry patterns for resilience.
     *
     * @param customerId the customer ID
     * @return user response or null if not found
     */
    @CircuitBreaker(name = "user-service", fallbackMethod = "getUserByIdFallback")
    @Retry(name = "user-service")
    public UserResponse getUserById(UUID customerId) {
        try {
            logger.info("Getting user information for customer ID: {}", customerId);
            
            return webClient
                    .get()
                    .uri(userServiceUrl + "/api/v1/users/{userId}", customerId)
                    .header("Authorization", getCurrentAuthorizationHeader())
                    .retrieve()
                    .bodyToMono(UserResponse.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            logger.warn("User not found for customer ID: {}", customerId);
            return null;
        } catch (Exception e) {
            logger.error("Error getting user information for customer ID {}: {}", customerId, e.getMessage());
            throw e;
        }
    }

    /**
     * Fallback method for user verification when circuit breaker is open.
     *
     * @param customerId the customer ID
     * @param ex the exception that occurred
     * @return false (assume user doesn't exist for safety)
     */
    public boolean verifyUserExistsFallback(UUID customerId, Exception ex) {
        logger.warn("User service is unavailable, using fallback for customer ID: {}. Error: {}", customerId, ex.getMessage());
        return false; // Fail safe - don't allow order creation if user service is down
    }

    /**
     * Fallback method for getting user information when circuit breaker is open.
     *
     * @param customerId the customer ID
     * @param ex the exception that occurred
     * @return null (assume user doesn't exist for safety)
     */
    public UserResponse getUserByIdFallback(UUID customerId, Exception ex) {
        logger.warn("User service is unavailable, using fallback for customer ID: {}. Error: {}", customerId, ex.getMessage());
        return null; // Fail safe - don't allow order creation if user service is down
    }

    /**
     * Gets the Authorization header from the current HTTP request.
     * This forwards the JWT token from the incoming request to the user service.
     *
     * @return the Authorization header value, or null if not available
     */
    private String getCurrentAuthorizationHeader() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null) {
                    logger.debug("Forwarding Authorization header to user service");
                    return authHeader;
                }
            }
        } catch (Exception e) {
            logger.warn("Could not extract Authorization header: {}", e.getMessage());
        }
        logger.warn("No Authorization header available for forwarding to user service");
        return null;
    }
}