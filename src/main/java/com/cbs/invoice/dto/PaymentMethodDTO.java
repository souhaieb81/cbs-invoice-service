package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for PaymentMethod lookup entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentMethodDTO {

    private String id;
    private String code;
    private String nameEn;
    private String nameFr;
    private String descriptionEn;
    private String descriptionFr;
    private Integer displayOrder;
    private Boolean active;

    /**
     * Returns the name based on the provided locale.
     * 
     * @param locale "en" for English, "fr" for French
     * @return the localized name
     */
    public String getName(String locale) {
        return "fr".equalsIgnoreCase(locale) ? nameFr : nameEn;
    }
}
