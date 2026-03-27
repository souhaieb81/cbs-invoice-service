package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for Client Invoice Report (Relevé).
 * Contains client information, list of invoices, and summary totals.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientReportDTO {

    // Client Information
    private String clientId;
    private String clientCode;
    private String clientLabel;
    private String clientTaxNumber;

    // List of all invoices for this client
    private List<InvoiceDTO> invoices;

    // Summary totals
    private BigDecimal totalAmountTtc;
    private BigDecimal totalDeposit;
    private BigDecimal totalWithholdingTax;
    private BigDecimal totalBalance;

    // Overall client payment status
    // PAID: All invoices are PAID
    // UNPAID: At least 1 invoice is UNPAID
    // PAID_PARTIALLY: No UNPAID invoices AND at least 1 is PAID_PARTIALLY
    private String overallStatus;
    private String overallStatusName;
}
