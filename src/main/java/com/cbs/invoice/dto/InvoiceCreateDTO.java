package com.cbs.invoice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for creating a new Invoice.
 * Note: Invoice number is auto-generated based on the sequence.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceCreateDTO {

    @NotNull(message = "Invoice date is required")
    private LocalDate date;

    @NotNull(message = "Amount TTC is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Amount TTC must be positive")
    private BigDecimal amountTtc;

    @DecimalMin(value = "0.0", inclusive = true, message = "Deposit must be positive")
    private BigDecimal deposit;

    @DecimalMin(value = "0.0", inclusive = true, message = "Withholding tax must be positive")
    private BigDecimal withholdingTax;

    @NotBlank(message = "Payment status code is required")
    private String paymentStatusCode;

    private String paymentMethodCode;

    private LocalDate dueDate;

    private String paymentReference;

    @NotBlank(message = "Client ID is required")
    private String clientId;
}
