package com.example.orderservice.service;

import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.user.service.UserServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for order operations.
 * Handles order creation with user verification.
 */
@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final UserServiceClient userServiceClient;

    /**
     * Constructor.
     *
     * @param orderRepository the order repository
     * @param userServiceClient the user service client
     */
    @Autowired
    public OrderService(OrderRepository orderRepository, UserServiceClient userServiceClient) {
        this.orderRepository = orderRepository;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Creates a new order after verifying the customer exists.
     *
     * @param request the order creation request
     * @return the created order response
     * @throws IllegalArgumentException if customer doesn't exist
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        logger.info("Creating order for customer ID: {}, product ID: {}, quantity: {}", 
                   request.getCustomerId(), request.getProductId(), request.getQuantity());

        // Verify customer exists by calling user service
        boolean customerExists = userServiceClient.verifyUserExists(request.getCustomerId());
        if (!customerExists) {
            logger.warn("Customer not found for ID: {}", request.getCustomerId());
            throw new IllegalArgumentException("Customer not found with ID: " + request.getCustomerId());
        }

        // Create new order with pending status
        Order order = new Order(
                request.getCustomerId(),
                request.getProductId(),
                request.getQuantity(),
                "pending"
        );

        Order savedOrder = orderRepository.save(order);
        logger.info("Order created successfully with ID: {}", savedOrder.getId());

        return convertToResponse(savedOrder);
    }

    /**
     * Gets an order by ID.
     *
     * @param orderId the order ID
     * @return the order response
     * @throws IllegalArgumentException if order not found
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId) {
        logger.info("Getting order by ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));

        return convertToResponse(order);
    }

    /**
     * Gets all orders for a customer.
     *
     * @param customerId the customer ID
     * @return list of order responses
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerId(UUID customerId) {
        logger.info("Getting orders for customer ID: {}", customerId);
        
        List<Order> orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        return orders.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Gets all orders by status.
     *
     * @param status the order status
     * @return list of order responses
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(String status) {
        logger.info("Getting orders by status: {}", status);
        
        List<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(status);
        return orders.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Gets all orders.
     *
     * @return list of all order responses
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        logger.info("Getting all orders");
        
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Updates order status.
     *
     * @param orderId the order ID
     * @param status the new status
     * @return the updated order response
     * @throws IllegalArgumentException if order not found or invalid status
     */
    public OrderResponse updateOrderStatus(UUID orderId, String status) {
        logger.info("Updating order status for ID: {} to status: {}", orderId, status);
        
        // Validate status
        if (!isValidStatus(status)) {
            throw new IllegalArgumentException("Invalid status: " + status + ". Valid statuses are: pending, completed, canceled");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));

        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        logger.info("Order status updated successfully for ID: {}", orderId);
        return convertToResponse(updatedOrder);
    }

    /**
     * Converts Order entity to OrderResponse DTO.
     *
     * @param order the order entity
     * @return the order response DTO
     */
    private OrderResponse convertToResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getProductId(),
                order.getQuantity(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    /**
     * Validates if the status is valid.
     *
     * @param status the status to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidStatus(String status) {
        return "pending".equals(status) || "completed".equals(status) || "canceled".equals(status);
    }
}