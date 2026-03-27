package com.cbs.invoice.dto.database;

/**
 * Response DTO for data path update/migration operations.
 */
public record DataPathMigrationResponse(
        boolean success,
        String message,
        String newPath,
        int filesCopied,
        long bytesCopied,
        String bytesCopiedFormatted,
        boolean restartRequired
) {}
