package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for Client entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDTO {

    private String id;
    private String code;
    private String label;
    private String taxNumber;
    private int invoiceCount;
    private String paymentStatus;
    private Instant createdAt;
    private Instant updatedAt;
}
