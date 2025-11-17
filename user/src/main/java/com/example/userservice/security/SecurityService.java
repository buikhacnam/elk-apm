package com.example.userservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Service providing security-related utility methods for authorization checks.
 * 
 * Used in @PreAuthorize annotations to check if the current user has access
 * to resources based on ownership or role.
 */
@Component("securityService")
public class SecurityService {

    /**
     * Checks if the authenticated user is accessing their own resource.
     *
     * @param userId The user ID of the resource being accessed
     * @return true if the authenticated user's ID matches the given userId
     */
    public boolean isSelf(UUID userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getDetails() == null) {
            return false;
        }
        String userIdFromToken = (String) authentication.getDetails();
        return userId.toString().equals(userIdFromToken);
    }

    /**
     * Checks if the authenticated user has the ADMIN role.
     *
     * @return true if the user has ROLE_ADMIN authority
     */
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}

