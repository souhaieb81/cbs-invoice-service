package com.cbs.invoice.config;

import com.cbs.invoice.security.UserPrincipal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.Optional;

/**
 * Configuration class for JPA Auditing.
 * Enables automatic population of created_at, updated_at, created_by, and updated_by fields.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider", dateTimeProviderRef = "dateTimeProvider")
public class JpaAuditingConfig {

    /**
     * Provides the current auditor (user) for created_by and updated_by fields.
     * Returns the username of the currently authenticated user, or "SYSTEM" if not authenticated.
     * 
     * @return AuditorAware instance that provides the current user
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.of("SYSTEM");
            }
            
            Object principal = authentication.getPrincipal();
            
            if (principal instanceof UserPrincipal userPrincipal) {
                return Optional.of(userPrincipal.getUsername());
            } else if (principal instanceof String username) {
                // For anonymous or system users
                return Optional.of(username.equals("anonymousUser") ? "SYSTEM" : username);
            }
            
            return Optional.of("SYSTEM");
        };
    }

    /**
     * Provides the current date/time for created_at and updated_at fields.
     * 
     * @return DateTimeProvider instance that provides the current timestamp
     */
    @Bean
    public DateTimeProvider dateTimeProvider() {
        return () -> Optional.of(Instant.now());
    }
}
