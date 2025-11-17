package com.example.userservice.address.service.impl;

import com.example.userservice.address.dto.AddressResponse;
import com.example.userservice.address.dto.CreateAddressRequest;
import com.example.userservice.address.dto.UpdateAddressRequest;
import com.example.userservice.address.entity.Address;
import com.example.userservice.address.repository.AddressRepository;
import com.example.userservice.address.service.AddressService;
import com.example.userservice.exception.ResourceNotFoundException;
import com.example.userservice.user.entity.User;
import com.example.userservice.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of AddressService.
 * 
 * Handles address management operations for users.
 */
@Service
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public AddressResponse createAddress(UUID userId, CreateAddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // If this new address is set as default, unset other default addresses for this user
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetOtherDefaultAddresses(userId, null); // null because we don't have an addressId yet
        }

        Address address = new Address();
        address.setUser(user);
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setStateProvince(request.getStateProvince());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setAddressType(request.getAddressType());
        address.setDefault(request.getIsDefault());

        Address savedAddress = addressRepository.save(address);
        return AddressResponse.fromEntity(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddressesByUserId(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        List<Address> addresses = addressRepository.findByUserId(userId);
        return addresses.stream()
                .map(AddressResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressByIdAndUserId(UUID addressId, UUID userId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));
        return AddressResponse.fromEntity(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(UUID addressId, UUID userId, UpdateAddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));

        // If this address is being set as default, unset other default addresses
        if (Boolean.TRUE.equals(request.getIsDefault()) && !address.isDefault()) {
            unsetOtherDefaultAddresses(userId, addressId);
        }

        // Update fields (only if provided)
        if (request.getAddressLine1() != null) {
            address.setAddressLine1(request.getAddressLine1());
        }
        if (request.getAddressLine2() != null) {
            address.setAddressLine2(request.getAddressLine2());
        }
        if (request.getCity() != null) {
            address.setCity(request.getCity());
        }
        if (request.getStateProvince() != null) {
            address.setStateProvince(request.getStateProvince());
        }
        if (request.getPostalCode() != null) {
            address.setPostalCode(request.getPostalCode());
        }
        if (request.getCountry() != null) {
            address.setCountry(request.getCountry());
        }
        if (request.getAddressType() != null) {
            address.setAddressType(request.getAddressType());
        }
        if (request.getIsDefault() != null) {
            address.setDefault(request.getIsDefault());
        }

        Address updatedAddress = addressRepository.save(address);
        return AddressResponse.fromEntity(updatedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(UUID addressId, UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));
        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(UUID addressId, UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Address addressToSetDefault = addressRepository.findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));

        if (!addressToSetDefault.isDefault()) {
            unsetOtherDefaultAddresses(userId, addressId);
            addressToSetDefault.setDefault(true);
            Address savedAddress = addressRepository.save(addressToSetDefault);
            return AddressResponse.fromEntity(savedAddress);
        }

        // If already default, no change needed, just return current state
        return AddressResponse.fromEntity(addressToSetDefault);
    }

    /**
     * Helper method to unset other default addresses for a user.
     * This ensures only one address is marked as default.
     *
     * @param userId The user ID
     * @param currentAddressIdToBecomeDefault The address that will become the default
     */
    private void unsetOtherDefaultAddresses(UUID userId, UUID currentAddressIdToBecomeDefault) {
        List<Address> defaultAddresses = addressRepository.findByUserIdAndIsDefaultTrue(userId);
        for (Address addr : defaultAddresses) {
            // If an existing address is default, and it's not the one we are currently trying to set as default
            if (addr.isDefault() && (currentAddressIdToBecomeDefault == null || !addr.getId().equals(currentAddressIdToBecomeDefault))) {
                addr.setDefault(false);
                addressRepository.save(addr);
            }
        }
    }
}

