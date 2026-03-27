package com.cbs.invoice.dto.database;

/**
 * Response DTO for size estimation.
 */
public record SizeEstimateResponse(
        long additionalInvoices,
        long currentSizeBytes,
        String currentSizeFormatted,
        long estimatedGrowthBytes,
        String estimatedGrowthFormatted,
        long estimatedTotalBytes,
        String estimatedTotalFormatted,
        boolean willExceedWarningThreshold,
        boolean willExceedCriticalThreshold
) {}
