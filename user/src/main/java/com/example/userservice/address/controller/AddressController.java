package com.example.userservice.address.controller;

import com.example.userservice.address.dto.AddressResponse;
import com.example.userservice.address.dto.CreateAddressRequest;
import com.example.userservice.address.dto.UpdateAddressRequest;
import com.example.userservice.address.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for address management operations.
 * 
 * Provides endpoints for managing user addresses (shipping and billing).
 */
@RestController
@RequestMapping("/api/v1/users/{userId}/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    /**
     * Creates a new address for a user.
     *
     * @param userId The UUID of the user
     * @param request DTO containing address details
     * @return ResponseEntity with the created AddressResponse and HTTP status 201 (Created)
     */
    @PostMapping
    @PreAuthorize("@securityService.isSelf(#userId)")
    public ResponseEntity<AddressResponse> createAddress(
            @PathVariable UUID userId,
            @Valid @RequestBody CreateAddressRequest request) {
        AddressResponse response = addressService.createAddress(userId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Gets all addresses for a user.
     *
     * @param userId The UUID of the user
     * @return ResponseEntity with list of AddressResponse
     */
    @GetMapping
    @PreAuthorize("@securityService.isSelf(#userId)")
    public ResponseEntity<List<AddressResponse>> getAddressesByUserId(@PathVariable UUID userId) {
        List<AddressResponse> responses = addressService.getAddressesByUserId(userId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Gets a specific address by ID.
     *
     * @param userId The UUID of the user
     * @param addressId The UUID of the address
     * @return ResponseEntity with AddressResponse
     */
    @GetMapping("/{addressId}")
    @PreAuthorize("@securityService.isSelf(#userId)")
    public ResponseEntity<AddressResponse> getAddressByIdAndUserId(
            @PathVariable UUID userId,
            @PathVariable UUID addressId) {
        AddressResponse response = addressService.getAddressByIdAndUserId(addressId, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing address.
     *
     * @param userId The UUID of the user
     * @param addressId The UUID of the address
     * @param request DTO containing updated address details
     * @return ResponseEntity with updated AddressResponse
     */
    @PutMapping("/{addressId}")
    @PreAuthorize("@securityService.isSelf(#userId)")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable UUID userId,
            @PathVariable UUID addressId,
            @Valid @RequestBody UpdateAddressRequest request) {
        AddressResponse response = addressService.updateAddress(addressId, userId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an address.
     *
     * @param userId The UUID of the user
     * @param addressId The UUID of the address
     * @return ResponseEntity with no content (HTTP 204)
     */
    @DeleteMapping("/{addressId}")
    @PreAuthorize("@securityService.isSelf(#userId)")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable UUID userId,
            @PathVariable UUID addressId) {
        addressService.deleteAddress(addressId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Sets an address as the default address.
     *
     * @param userId The UUID of the user
     * @param addressId The UUID of the address
     * @return ResponseEntity with updated AddressResponse
     */
    @PatchMapping("/{addressId}/default")
    @PreAuthorize("@securityService.isSelf(#userId)")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @PathVariable UUID userId,
            @PathVariable UUID addressId) {
        AddressResponse response = addressService.setDefaultAddress(addressId, userId);
        return ResponseEntity.ok(response);
    }
}

