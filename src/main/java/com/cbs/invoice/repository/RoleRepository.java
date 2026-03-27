package com.cbs.invoice.repository;

import com.cbs.invoice.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Role entity operations.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, String> {

    /**
     * Find a role by its code.
     *
     * @param code the role code (e.g., ROLE_ADMIN)
     * @return the role if found
     */
    Optional<Role> findByCode(String code);

    /**
     * Check if a role exists by its code.
     *
     * @param code the role code
     * @return true if exists
     */
    boolean existsByCode(String code);
}
