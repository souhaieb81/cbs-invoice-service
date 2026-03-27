package com.cbs.invoice.repository;

import com.cbs.invoice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * Repository for User entity operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find a user by username.
     *
     * @param username the username
     * @return the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by email.
     *
     * @param email the email address
     * @return the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists by username.
     *
     * @param username the username
     * @return true if exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if a user exists by email.
     *
     * @param email the email address
     * @return true if exists
     */
    boolean existsByEmail(String email);

    /**
     * Update last login timestamp for a user.
     *
     * @param username the username
     * @param lastLoginAt the login timestamp
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :lastLoginAt WHERE u.username = :username")
    void updateLastLoginAt(@Param("username") String username, @Param("lastLoginAt") Instant lastLoginAt);

    /**
     * Increment failed login attempts for a user.
     *
     * @param username the username
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = u.failedLoginAttempts + 1 WHERE u.username = :username")
    void incrementFailedLoginAttempts(@Param("username") String username);

    /**
     * Reset failed login attempts and unlock account.
     *
     * @param username the username
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = 0, u.accountNonLocked = true, u.lockedAt = null WHERE u.username = :username")
    void resetFailedLoginAttempts(@Param("username") String username);

    /**
     * Lock a user account.
     *
     * @param username the username
     * @param lockedAt the lock timestamp
     */
    @Modifying
    @Query("UPDATE User u SET u.accountNonLocked = false, u.lockedAt = :lockedAt WHERE u.username = :username")
    void lockAccount(@Param("username") String username, @Param("lockedAt") Instant lockedAt);
}
