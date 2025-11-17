package com.example.orderservice.repository;

import com.example.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Order entity.
 * Provides data access methods for order operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Finds all orders by customer ID.
     *
     * @param customerId the customer ID
     * @return list of orders for the customer
     */
    List<Order> findByCustomerId(UUID customerId);

    /**
     * Finds all orders by product ID.
     *
     * @param productId the product ID
     * @return list of orders for the product
     */
    List<Order> findByProductId(UUID productId);

    /**
     * Finds all orders by status.
     *
     * @param status the order status
     * @return list of orders with the specified status
     */
    List<Order> findByStatus(String status);

    /**
     * Finds orders by customer ID and status.
     *
     * @param customerId the customer ID
     * @param status the order status
     * @return list of orders for the customer with the specified status
     */
    List<Order> findByCustomerIdAndStatus(UUID customerId, String status);

    /**
     * Counts orders by customer ID.
     *
     * @param customerId the customer ID
     * @return number of orders for the customer
     */
    long countByCustomerId(UUID customerId);

    /**
     * Finds orders by customer ID ordered by creation date descending.
     *
     * @param customerId the customer ID
     * @return list of orders for the customer ordered by creation date
     */
    @Query("SELECT o FROM Order o WHERE o.customerId = :customerId ORDER BY o.createdAt DESC")
    List<Order> findByCustomerIdOrderByCreatedAtDesc(@Param("customerId") UUID customerId);

    /**
     * Finds orders by status ordered by creation date descending.
     *
     * @param status the order status
     * @return list of orders with the specified status ordered by creation date
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.createdAt DESC")
    List<Order> findByStatusOrderByCreatedAtDesc(@Param("status") String status);

    /**
     * Checks if an order exists by customer ID and product ID.
     *
     * @param customerId the customer ID
     * @param productId the product ID
     * @return true if order exists, false otherwise
     */
    boolean existsByCustomerIdAndProductId(UUID customerId, UUID productId);
}