package com.example.userservice.user.repository;

import com.example.userservice.user.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Permission entity.
 * 
 * Provides CRUD operations and custom query methods for permissions.
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    /**
     * Find a permission by its name.
     *
     * @param name The permission name (e.g., "READ_USER", "WRITE_USER")
     * @return An Optional containing the permission if found
     */
    Optional<Permission> findByName(String name);

    /**
     * Check if a permission exists with the given name.
     *
     * @param name The permission name to check
     * @return true if a permission exists with this name, false otherwise
     */
    boolean existsByName(String name);
}

