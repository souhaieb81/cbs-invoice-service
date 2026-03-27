package com.cbs.invoice.service.invoice;

import com.cbs.invoice.dto.BulkInvoiceImportRequestDTO;
import com.cbs.invoice.dto.BulkInvoiceImportResultDTO;

/**
 * Service for bulk importing invoices from external sources (e.g., Excel files).
 */
public interface ImportService {

    /**
     * Imports a batch of invoices, creating clients as needed.
     *
     * @param request the import request containing invoice items
     * @return the result summary with success/failure counts and error details
     */
    BulkInvoiceImportResultDTO importInvoices(BulkInvoiceImportRequestDTO request);
}
