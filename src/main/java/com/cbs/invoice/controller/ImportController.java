package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.dto.BulkInvoiceImportRequestDTO;
import com.cbs.invoice.dto.BulkInvoiceImportResultDTO;
import com.cbs.invoice.service.invoice.ImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for bulk import operations.
 */
@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
@Slf4j
public class ImportController {

    private final ImportService importService;

    /**
     * Bulk import invoices from parsed Excel data.
     * Automatically creates clients that don't exist.
     */
    @PostMapping("/invoices")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<BulkInvoiceImportResultDTO>> importInvoices(
            @RequestBody BulkInvoiceImportRequestDTO request) {
        log.info("Received bulk import request with {} items", 
                request.getItems() != null ? request.getItems().size() : 0);

        BulkInvoiceImportResultDTO result = importService.importInvoices(request);

        return ResponseEntity.ok(ApiResponse.success(result, 
                "Import completed: " + result.getSuccessCount() + " success, " + result.getFailureCount() + " failures"));
    }
}
