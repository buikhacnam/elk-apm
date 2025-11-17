package com.example.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Order Service.
 * 
 * This microservice handles order management including:
 * - Creating new orders
 * - Verifying customer existence via user service
 * - Managing order status (pending, completed, canceled)
 * - Providing order lookup and management APIs
 */
@SpringBootApplication
public class OrderServiceApplication {

    /**
     * Main method to start the Order Service application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}