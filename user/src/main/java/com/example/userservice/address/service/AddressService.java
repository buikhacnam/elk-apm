package com.example.userservice.address.service;

import com.example.userservice.address.dto.AddressResponse;
import com.example.userservice.address.dto.CreateAddressRequest;
import com.example.userservice.address.dto.UpdateAddressRequest;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for address management operations.
 */
public interface AddressService {

    /**
     * Creates a new address for a user.
     *
     * @param userId The ID of the user
     * @param request The address creation request
     * @return AddressResponse DTO for the created address
     */
    AddressResponse createAddress(UUID userId, CreateAddressRequest request);

    /**
     * Gets all addresses for a specific user.
     *
     * @param userId The ID of the user
     * @return List of AddressResponse DTOs
     */
    List<AddressResponse> getAddressesByUserId(UUID userId);

    /**
     * Gets a specific address by ID and user ID.
     *
     * @param addressId The ID of the address
     * @param userId The ID of the user
     * @return AddressResponse DTO
     */
    AddressResponse getAddressByIdAndUserId(UUID addressId, UUID userId);

    /**
     * Updates an existing address.
     *
     * @param addressId The ID of the address to update
     * @param userId The ID of the user
     * @param request The address update request
     * @return AddressResponse DTO for the updated address
     */
    AddressResponse updateAddress(UUID addressId, UUID userId, UpdateAddressRequest request);

    /**
     * Deletes an address.
     *
     * @param addressId The ID of the address to delete
     * @param userId The ID of the user
     */
    void deleteAddress(UUID addressId, UUID userId);

    /**
     * Sets an address as the default address.
     *
     * @param addressId The ID of the address
     * @param userId The ID of the user
     * @return AddressResponse DTO for the updated address
     */
    AddressResponse setDefaultAddress(UUID addressId, UUID userId);
}

