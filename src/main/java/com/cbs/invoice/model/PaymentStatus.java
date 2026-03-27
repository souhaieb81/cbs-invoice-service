package com.cbs.invoice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Lookup entity representing payment statuses.
 * Static/reference data: PAID, UNPAID, etc.
 */
@Entity
@Table(name = "payment_statuses")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class PaymentStatus extends BaseLookupEntity {

    // Predefined codes as constants for type-safe usage in code
    public static final String CODE_UNPAID = "UNPAID";
    public static final String CODE_PAID = "PAID";
    public static final String CODE_PAID_PARTIALLY = "PAID_PARTIALLY";
}
