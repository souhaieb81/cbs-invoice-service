package com.cbs.invoice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Entity representing a user role for authorization.
 * Roles define what actions a user can perform in the application.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Role extends BaseEntity {

    /**
     * Unique role code (e.g., ROLE_ADMIN, ROLE_USER).
     * Spring Security convention requires the ROLE_ prefix.
     */
    @Column(name = "code", length = 50, nullable = false, unique = true)
    private String code;

    /**
     * Display name in English.
     */
    @Column(name = "name_en", length = 100, nullable = false)
    private String nameEn;

    /**
     * Display name in French.
     */
    @Column(name = "name_fr", length = 100, nullable = false)
    private String nameFr;

    /**
     * Description of the role's permissions in English.
     */
    @Column(name = "description_en", length = 255)
    private String descriptionEn;

    /**
     * Description of the role's permissions in French.
     */
    @Column(name = "description_fr", length = 255)
    private String descriptionFr;

    /**
     * Whether this role is active and can be assigned.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
