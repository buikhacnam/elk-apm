package com.example.userservice.user.dto;

import com.example.userservice.user.entity.User;

/**
 * Internal DTO used during token generation.
 * Contains the JWT token and the full user entity.
 */
public class TokenGenerationResult {

    private final String token;
    private final User user;

    public TokenGenerationResult(String token, User user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }
}

