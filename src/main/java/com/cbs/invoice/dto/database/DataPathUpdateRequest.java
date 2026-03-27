package com.cbs.invoice.dto.database;

/**
 * Request DTO for updating the data path.
 */
public record DataPathUpdateRequest(
        String newPath,
        Boolean migrateData  // null = true (default to migrate)
) {
    /**
     * Returns whether data should be migrated, defaulting to true if not specified.
     */
    public boolean shouldMigrateData() {
        return migrateData == null || migrateData;
    }
}
