package com.cbs.invoice.service.impl;

import com.cbs.invoice.exception.DuplicateResourceException;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.model.User;
import com.cbs.invoice.repository.UserRepository;
import com.cbs.invoice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of UserService for user management operations.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User createUser(User user) {
        log.info("Creating new user: {}", user.getUsername());

        // Check for duplicates
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateResourceException("User", "username", user.getUsername());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("User", "email", user.getEmail());
        }

        // Encode password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    @Override
    public User updateUser(User user) {
        log.info("Updating user: {}", user.getUsername());

        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", user.getId()));

        // Check for duplicate username (if changed)
        if (!existingUser.getUsername().equals(user.getUsername()) 
                && userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateResourceException("User", "username", user.getUsername());
        }

        // Check for duplicate email (if changed)
        if (!existingUser.getEmail().equals(user.getEmail()) 
                && userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("User", "email", user.getEmail());
        }

        // Update fields (password is updated separately if needed)
        existingUser.setUsername(user.getUsername());
        existingUser.setEmail(user.getEmail());
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEnabled(user.isEnabled());

        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(String id) {
        log.info("Deleting user with id: {}", id);

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", "id", id);
        }

        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void recordSuccessfulLogin(String username) {
        log.debug("Recording successful login for user: {}", username);
        userRepository.updateLastLoginAt(username, Instant.now());
        userRepository.resetFailedLoginAttempts(username);
    }

    @Override
    public void recordFailedLogin(String username) {
        log.warn("Recording failed login attempt for user: {}", username);

        userRepository.incrementFailedLoginAttempts(username);

        // Check if account should be locked
        userRepository.findByUsername(username).ifPresent(user -> {
            if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
                log.warn("Locking account for user: {} after {} failed attempts", 
                        username, MAX_FAILED_ATTEMPTS);
                userRepository.lockAccount(username, Instant.now());
            }
        });
    }

    @Override
    public void unlockAccount(String username) {
        log.info("Unlocking account for user: {}", username);
        userRepository.resetFailedLoginAttempts(username);
    }
}
