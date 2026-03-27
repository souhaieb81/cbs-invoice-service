package com.cbs.invoice.service;

import com.cbs.invoice.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for user management operations.
 */
public interface UserService {

    /**
     * Find a user by username.
     *
     * @param username the username
     * @return the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by ID.
     *
     * @param id the user ID
     * @return the user if found
     */
    Optional<User> findById(String id);

    /**
     * Get all users.
     *
     * @return list of all users
     */
    List<User> findAll();

    /**
     * Create a new user.
     *
     * @param user the user to create
     * @return the created user
     */
    User createUser(User user);

    /**
     * Update an existing user.
     *
     * @param user the user to update
     * @return the updated user
     */
    User updateUser(User user);

    /**
     * Delete a user by ID.
     *
     * @param id the user ID
     */
    void deleteUser(String id);

    /**
     * Check if a username already exists.
     *
     * @param username the username
     * @return true if exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if an email already exists.
     *
     * @param email the email
     * @return true if exists
     */
    boolean existsByEmail(String email);

    /**
     * Record a successful login for the user.
     *
     * @param username the username
     */
    void recordSuccessfulLogin(String username);

    /**
     * Record a failed login attempt for the user.
     *
     * @param username the username
     */
    void recordFailedLogin(String username);

    /**
     * Unlock a user account.
     *
     * @param username the username
     */
    void unlockAccount(String username);
}
