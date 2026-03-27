package com.cbs.invoice.dto;

import java.time.Instant;
import java.util.Set;

/**
 * DTO for returning User data (without password).
 */
public record UserDTO(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        String fullName,
        boolean enabled,
        boolean accountNonExpired,
        boolean accountNonLocked,
        boolean credentialsNonExpired,
        Instant lastLoginAt,
        int failedLoginAttempts,
        Set<String> roles,
        Instant createdAt,
        String createdBy
) {}
