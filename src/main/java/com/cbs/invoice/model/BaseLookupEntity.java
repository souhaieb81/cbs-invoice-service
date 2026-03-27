package com.cbs.invoice.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Base entity class for all lookup/reference tables.
 * Provides common fields for bilingual labels (English/French) and display settings.
 */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class BaseLookupEntity extends BaseEntity {

    /**
     * Unique code identifier (uppercase, e.g., "PAID", "CASH").
     */
    @Column(name = "code", length = 20, nullable = false, unique = true)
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
     * Description in English.
     */
    @Column(name = "description_en", length = 255)
    private String descriptionEn;

    /**
     * Description in French.
     */
    @Column(name = "description_fr", length = 255)
    private String descriptionFr;

    /**
     * Display order for UI sorting.
     */
    @Column(name = "display_order")
    private Integer displayOrder = 0;

    /**
     * Whether this lookup value is active and can be used.
     */
    @Column(name = "active")
    private Boolean active = true;

    /**
     * Returns the name based on the provided locale.
     * 
     * @param locale "en" for English, "fr" for French
     * @return the localized name
     */
    public String getName(String locale) {
        return "fr".equalsIgnoreCase(locale) ? nameFr : nameEn;
    }

    /**
     * Returns the description based on the provided locale.
     * 
     * @param locale "en" for English, "fr" for French
     * @return the localized description
     */
    public String getDescription(String locale) {
        return "fr".equalsIgnoreCase(locale) ? descriptionFr : descriptionEn;
    }
}
