package com.cbs.invoice.dto.database;

/**
 * Response DTO for maintenance operations.
 */
public record MaintenanceResponse(
        boolean success,
        String message,
        long sizeBefore,
        long sizeAfter,
        long spaceSaved
) {}
