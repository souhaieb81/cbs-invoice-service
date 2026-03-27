package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for bulk importing invoices from an Excel file.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkInvoiceImportRequestDTO {

    /** List of invoice items to import. */
    private List<BulkInvoiceImportItemDTO> items;
}
