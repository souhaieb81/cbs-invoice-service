package com.cbs.invoice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Lookup entity representing payment methods.
 * Static/reference data: CASH, CHECK, etc.
 */
@Entity
@Table(name = "payment_methods")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class PaymentMethod extends BaseLookupEntity {

    // Predefined codes as constants for type-safe usage in code
    public static final String CODE_CASH = "CASH";
    public static final String CODE_CHECK = "CHECK";
}
