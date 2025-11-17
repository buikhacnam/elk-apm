package com.example.userservice.user.dto;

/**
 * DTO for JWT authentication response.
 * Contains the JWT token and basic user information.
 */
public class JwtResponse {

    private String token;
    private String email;
    private String userId;

    public JwtResponse(String token, String email, String userId) {
        this.token = token;
        this.email = email;
        this.userId = userId;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}

