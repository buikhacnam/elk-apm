package com.example.userservice.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for user profile update requests.
 * Contains fields that can be updated by the user.
 */
public class UserRequest {

    @NotBlank(message = "First name should not be blank")
    @Size(min = 1, max = 50, message = "First name should be 1 to 50 characters")
    private String firstName;

    @NotBlank(message = "Last name should not be blank")
    @Size(min = 1, max = 50, message = "Last name should be 1 to 50 characters")
    private String lastName;

    // Getters and Setters
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}

