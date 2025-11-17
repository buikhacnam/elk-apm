package com.example.userservice.address.repository;

import com.example.userservice.address.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Address entity.
 * 
 * Provides CRUD operations and custom query methods for addresses.
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

    /**
     * Find all addresses for a specific user.
     *
     * @param userId The ID of the user
     * @return List of addresses belonging to the user
     */
    @Query("SELECT a FROM Address a WHERE a.user.id = :userId ORDER BY a.isDefault DESC, a.createdAt DESC")
    List<Address> findByUserId(UUID userId);

    /**
     * Find the default address for a user by address type.
     *
     * @param userId The ID of the user
     * @param addressType The type of address (SHIPPING or BILLING)
     * @return An Optional containing the default address if found
     */
    @Query("SELECT a FROM Address a WHERE a.user.id = :userId AND a.addressType = :addressType AND a.isDefault = true")
    Optional<Address> findDefaultAddressByUserIdAndType(UUID userId, String addressType);

    /**
     * Find all addresses for a user by address type.
     *
     * @param userId The ID of the user
     * @param addressType The type of address (SHIPPING or BILLING)
     * @return List of addresses of the specified type
     */
    @Query("SELECT a FROM Address a WHERE a.user.id = :userId AND a.addressType = :addressType ORDER BY a.isDefault DESC, a.createdAt DESC")
    List<Address> findByUserIdAndAddressType(UUID userId, String addressType);

    /**
     * Count addresses for a specific user.
     *
     * @param userId The ID of the user
     * @return The number of addresses
     */
    long countByUserId(UUID userId);

    /**
     * Find an address by its ID and user ID.
     * This ensures the address belongs to the specified user.
     *
     * @param addressId The ID of the address
     * @param userId The ID of the user
     * @return An Optional containing the address if found
     */
    @Query("SELECT a FROM Address a WHERE a.id = :addressId AND a.user.id = :userId")
    Optional<Address> findByIdAndUserId(UUID addressId, UUID userId);

    /**
     * Find all default addresses for a user.
     *
     * @param userId The ID of the user
     * @return List of default addresses
     */
    @Query("SELECT a FROM Address a WHERE a.user.id = :userId AND a.isDefault = true")
    List<Address> findByUserIdAndIsDefaultTrue(UUID userId);
}

