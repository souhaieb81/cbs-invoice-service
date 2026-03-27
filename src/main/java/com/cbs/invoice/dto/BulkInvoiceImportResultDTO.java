package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO for bulk import operation.
 * Contains summary statistics and details of any errors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkInvoiceImportResultDTO {

    /** Total number of rows processed. */
    private int totalRows;

    /** Number of invoices successfully imported. */
    private int successCount;

    /** Number of rows that failed. */
    private int failureCount;

    /** Number of new clients created during import. */
    private int newClientsCreated;

    /** Details of each failed row. */
    @Builder.Default
    private List<ImportError> errors = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImportError {
        /** Row number in the Excel file. */
        private int rowNumber;

        /** Client code from the row. */
        private String clientCode;

        /** Error message describing what went wrong. */
        private String message;
    }
}
