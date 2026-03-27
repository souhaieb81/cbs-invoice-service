package com.cbs.invoice.dto.database;

import java.util.Map;

/**
 * Response DTO for database health endpoint.
 */
public record DatabaseHealthResponse(
        String status,
        long databaseSizeBytes,
        String databaseSizeFormatted,
        long diskFreeSpaceBytes,
        String diskFreeSpaceFormatted,
        Map<String, Long> tableRowCounts,
        long totalRows,
        String recommendations
) {}
