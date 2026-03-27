package com.cbs.invoice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing an application user with authentication credentials.
 * Users are authenticated via username/password and authorized based on their roles.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class User extends BaseEntity {

    /**
     * Unique username for login.
     */
    @Column(name = "username", length = 50, nullable = false, unique = true)
    private String username;

    /**
     * BCrypt encoded password.
     */
    @Column(name = "password", length = 100, nullable = false)
    private String password;

    /**
     * User's email address.
     */
    @Column(name = "email", length = 255, nullable = false, unique = true)
    private String email;

    /**
     * User's first name.
     */
    @Column(name = "first_name", length = 100, nullable = false)
    private String firstName;

    /**
     * User's last name.
     */
    @Column(name = "last_name", length = 100, nullable = false)
    private String lastName;

    /**
     * Whether the user account is enabled.
     */
    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private boolean enabled = true;

    /**
     * Whether the user account is not expired.
     */
    @Column(name = "account_non_expired", nullable = false)
    @Builder.Default
    private boolean accountNonExpired = true;

    /**
     * Whether the user account is not locked.
     */
    @Column(name = "account_non_locked", nullable = false)
    @Builder.Default
    private boolean accountNonLocked = true;

    /**
     * Whether the user credentials are not expired.
     */
    @Column(name = "credentials_non_expired", nullable = false)
    @Builder.Default
    private boolean credentialsNonExpired = true;

    /**
     * Timestamp of the last successful login.
     */
    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    /**
     * Number of failed login attempts.
     */
    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    /**
     * Timestamp when the account was locked.
     */
    @Column(name = "locked_at")
    private Instant lockedAt;

    /**
     * User's roles for authorization.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * Returns the user's full name.
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Adds a role to this user.
     */
    public void addRole(Role role) {
        this.roles.add(role);
    }

    /**
     * Removes a role from this user.
     */
    public void removeRole(Role role) {
        this.roles.remove(role);
    }
}
