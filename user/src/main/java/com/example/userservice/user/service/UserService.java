package com.example.userservice.user.service;

import com.example.userservice.user.dto.UserRegistrationRequest;
import com.example.userservice.user.dto.UserRequest;
import com.example.userservice.user.dto.UserResponse;
import com.example.userservice.user.entity.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for user management operations.
 */
public interface UserService {

    /**
     * Registers a new user based on the provided registration request.
     *
     * @param registrationRequest DTO containing user registration details
     * @return UserResponse DTO for the newly created user
     * @throws IllegalArgumentException if the email is already in use or other validation fails
     */
    UserResponse registerUser(UserRegistrationRequest registrationRequest);

    /**
     * Finds a user by their email address.
     *
     * @param email The email address to search for
     * @return An Optional containing the UserResponse DTO if a user is found, otherwise empty
     */
    Optional<UserResponse> findUserByEmail(String email);

    /**
     * Finds a user by their ID.
     *
     * @param userId The UUID of the user to find
     * @return An Optional containing the UserResponse DTO if a user is found, otherwise empty
     */
    Optional<UserResponse> findUserById(UUID userId);

    /**
     * Finds a user entity by their email address.
     * Used internally for authentication and authorization.
     *
     * @param email The email address to search for
     * @return An Optional containing the User entity if a user is found, otherwise empty
     */
    Optional<User> findUserEntityByEmail(String email);

    /**
     * Updates user profile information.
     *
     * @param userId The ID of the user to update
     * @param userRequest The updated user information
     * @return UserResponse DTO for the updated user
     */
    UserResponse updateUser(UUID userId, UserRequest userRequest);
}

