package com.example.userservice.user.repository;

import com.example.userservice.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Role entity.
 * 
 * Provides CRUD operations and custom query methods for roles.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Find a role by its name.
     *
     * @param name The role name (e.g., "USER", "ADMIN")
     * @return An Optional containing the role if found
     */
    Optional<Role> findByName(String name);

    /**
     * Check if a role exists with the given name.
     *
     * @param name The role name to check
     * @return true if a role exists with this name, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Find a role by name and fetch its permissions eagerly.
     *
     * @param name The role name
     * @return An Optional containing the role with permissions loaded
     */
    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions WHERE r.name = :name")
    Optional<Role> findByNameWithPermissions(String name);
}

