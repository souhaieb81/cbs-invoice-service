package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * DTO for Invoice entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceDTO {

    private String id;
    private String number;
    private LocalDate date;
    private BigDecimal amountTtc;
    private BigDecimal deposit;
    private BigDecimal withholdingTax;
    private BigDecimal outstandingBalance;
    
    // Payment Status
    private String paymentStatusId;
    private String paymentStatusCode;
    private String paymentStatusName;
    
    // Payment Method
    private String paymentMethodId;
    private String paymentMethodCode;
    private String paymentMethodName;
    
    // Payment details for CHECK/BILLS
    private LocalDate dueDate;
    private String paymentReference;
    
    // Client
    private String clientId;
    private String clientCode;
    private String clientLabel;
    
    private Instant createdAt;
    private Instant updatedAt;
}
