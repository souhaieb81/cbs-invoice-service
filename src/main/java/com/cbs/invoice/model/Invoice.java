package com.cbs.invoice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity representing an invoice for a client order.
 * Contains financial details including amount, deposit, and payment status.
 */
@Entity
@Table(name = "invoices", indexes = {
    @Index(name = "idx_invoice_number", columnList = "number", unique = true),
    @Index(name = "idx_invoice_client", columnList = "client_id"),
    @Index(name = "idx_invoice_payment_status", columnList = "payment_status_id"),
    @Index(name = "idx_invoice_date", columnList = "invoice_date")
})

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice extends BaseEntity {

    /**
     * Invoice number in format YYYY-NNN (e.g., 2026-001).
     * The sequential part resets each year. Unique across all invoices.
     */
    @Column(name = "number", nullable = false, unique = true, length = 8)
    private String number;

    /**
     * Date of the invoice.
     */
    @Column(name = "invoice_date", nullable = false)
    private LocalDate date;

    /**
     * Total amount including tax (TTC - Toutes Taxes Comprises).
     */
    @Column(name = "amount_ttc", precision = 10, scale = 3, nullable = false)
    private BigDecimal amountTtc;

    /**
     * Deposit amount already paid by the client.
     */
    @Column(name = "deposit", precision = 10, scale = 3)
    @Builder.Default
    private BigDecimal deposit = BigDecimal.ZERO;

    /**
     * Withholding tax (Retenue à la source) deducted from payment.
     * Only applicable when deposit > 0.
     */
    @Column(name = "withholding_tax", precision = 10, scale = 3)
    @Builder.Default
    private BigDecimal withholdingTax = BigDecimal.ZERO;

    /**
     * Payment status of the invoice (references lookup table).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_status_id", nullable = false)
    private PaymentStatus paymentStatus;

    /**
     * Payment method used (references lookup table).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_method_id")
    private PaymentMethod paymentMethod;

    /**
     * Due date for payment (applicable for CHECK and BILLS payment methods).
     */
    @Column(name = "due_date")
    private LocalDate dueDate;

    /**
     * Payment reference number (e.g., check number or bill number).
     * Applicable for CHECK and BILLS payment methods.
     */
    @Column(name = "payment_reference", length = 50)
    private String paymentReference;

    /**
    * The client who owns this invoice.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    /**
     * Calculates the outstanding balance (amount still to be paid).
     * Returns 0 if the invoice is fully paid (status = PAID).
     * Formula: amountTtc - (withholdingTax + deposit)
     * 
     * @return the remaining amount
     */
    public BigDecimal getOutstandingBalance() {
        if (paymentStatus != null && PaymentStatus.CODE_PAID.equals(paymentStatus.getCode())) {
            return BigDecimal.ZERO;
        }
        BigDecimal effectiveDeposit = deposit != null ? deposit : BigDecimal.ZERO;
        BigDecimal effectiveWithholdingTax = withholdingTax != null ? withholdingTax : BigDecimal.ZERO;
        return amountTtc.subtract(effectiveWithholdingTax).subtract(effectiveDeposit);
    }

    /**
     * Checks if the invoice is fully paid.
     * 
     * @return true if outstanding balance is zero or negative
     */
    public boolean isFullyPaid() {
        return getOutstandingBalance().compareTo(BigDecimal.ZERO) <= 0;
    }

    /**
     * Formats an invoice number in the YYYY-NNN pattern.
     * 
     * @param year the invoice year
     * @param sequentialNumber the sequential number within the year
     * @return formatted number (e.g., "2026-001")
     */
    public static String formatNumber(int year, long sequentialNumber) {
        return String.format("%d-%03d", year, sequentialNumber);
    }

    /**
     * Extracts the year part from a formatted invoice number.
     * 
     * @param number the formatted invoice number (e.g., "2026-001")
     * @return the year, or -1 if the format is invalid
     */
    public static int extractYear(String number) {
        if (number == null || !number.contains("-")) return -1;
        try {
            return Integer.parseInt(number.split("-")[0]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Extracts the sequential part from a formatted invoice number.
     * 
     * @param number the formatted invoice number (e.g., "2026-001")
     * @return the sequential number, or -1 if the format is invalid
     */
    public static long extractSequential(String number) {
        if (number == null || !number.contains("-")) return -1;
        try {
            return Long.parseLong(number.split("-")[1]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return -1;
        }
    }
}
