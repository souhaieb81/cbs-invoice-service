package com.cbs.invoice.dto;

/**
 * DTO for returning Role data.
 */
public record RoleDTO(
        String id,
        String code,
        String nameEn,
        String nameFr,
        String descriptionEn,
        String descriptionFr,
        boolean active
) {}
