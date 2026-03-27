package com.cbs.invoice.dto.database;

import java.util.List;

/**
 * Response DTO for listing data files that would be migrated.
 */
public record DataFilesResponse(
        List<DataFileInfo> files,
        long totalSizeBytes,
        String totalSizeFormatted
) {
    /**
     * DTO for individual data file information.
     */
    public record DataFileInfo(
            String fileName,
            String fullPath,
            long sizeBytes,
            String sizeFormatted,
            String lastModified
    ) {}
}
