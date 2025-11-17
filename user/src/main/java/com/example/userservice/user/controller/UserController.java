package com.example.userservice.user.controller;

import com.example.userservice.user.dto.*;
import com.example.userservice.user.service.UserService;
import com.example.userservice.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * REST Controller for user management operations.
 * 
 * Provides endpoints for user registration, authentication, and profile management.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Autowired
    public UserController(UserService userService, 
                         AuthenticationManager authenticationManager, 
                         JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Endpoint to register a new user.
     *
     * @param registrationRequest DTO containing user registration details
     * @return ResponseEntity with the created UserResponse and HTTP status 201 (Created)
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRegistrationRequest registrationRequest) {
        UserResponse newUser = userService.registerUser(registrationRequest);
        return new ResponseEntity<>(newUser, HttpStatus.CREATED);
    }

    /**
     * Endpoint for user login. Authenticates and returns a JWT.
     *
     * @param loginRequest DTO containing user credentials
     * @return ResponseEntity with JWT token or error message
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
                )
            );
            
            TokenGenerationResult result = jwtTokenProvider.generateToken(authentication);
            return ResponseEntity.ok(new JwtResponse(
                result.getToken(),
                result.getUser().getEmail(),
                result.getUser().getId().toString()
            ));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }
    }

    /**
     * Endpoint to get a user by their email address.
     *
     * @param email The email address of the user
     * @return ResponseEntity with UserResponse if found (HTTP 200 OK), or 404 Not Found
     */
    @PreAuthorize("authentication.name == #email")
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
        Optional<UserResponse> userResponseOptional = userService.findUserByEmail(email);

        if (userResponseOptional.isPresent()) {
            UserResponse userResponse = userResponseOptional.get();
            return ResponseEntity.ok(userResponse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint to get a user by their ID.
     *
     * @param userId The UUID of the user
     * @return ResponseEntity with UserResponse if found (HTTP 200 OK), or 404 Not Found
     */
    @PreAuthorize("@securityService.isSelf(#userId) or hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID userId) {
        return userService.findUserById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Endpoint to update user profile information.
     *
     * @param userId The UUID of the user
     * @param userRequest DTO containing updated user information
     * @return ResponseEntity with updated UserResponse
     */
    @PreAuthorize("@securityService.isSelf(#userId)")
    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUserById(
            @PathVariable UUID userId,
            @Valid @RequestBody UserRequest userRequest) {
        UserResponse userResponse = userService.updateUser(userId, userRequest);
        return ResponseEntity.ok(userResponse);
    }

    /**
     * Example endpoint for admin-only access.
     *
     * @return ResponseEntity with success message
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin-only")
    public ResponseEntity<String> adminOnlyEndpoint() {
        return ResponseEntity.ok("You are an admin!");
    }

    /**
     * Example endpoint for user or admin access.
     *
     * @return ResponseEntity with success message
     */
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/user-or-admin")
    public ResponseEntity<String> userOrAdminEndpoint() {
        return ResponseEntity.ok("You are a user or admin!");
    }
}

