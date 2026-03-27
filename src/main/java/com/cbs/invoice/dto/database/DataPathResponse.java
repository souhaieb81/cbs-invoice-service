package com.cbs.invoice.dto.database;

/**
 * Response DTO for data path configuration.
 * Provides information about where data is stored and allows the UI to show
 * the current configuration and offer options to change it.
 */
public record DataPathResponse(
        /** The current data directory path */
        String dataPath,
        /** Path to the database file (without extension) */
        String databasePath,
        /** Path to the backup directory */
        String backupPath,
        /** Total disk space in bytes */
        long totalSpaceBytes,
        /** Total disk space in GB */
        long totalSpaceGB,
        /** Usable/free disk space in bytes */
        long usableSpaceBytes,
        /** Usable/free disk space in GB */
        long usableSpaceGB,
        /** Percentage of disk space used */
        double usedPercentage,
        /** Whether there is sufficient disk space (>100MB) */
        boolean hasSufficientSpace,
        /** Whether the user has configured a custom data path */
        boolean hasCustomPath,
        /** The default data path (used if no custom path is set) */
        String defaultPath,
        /** Path to the user's config file where preferences are stored */
        String configFilePath
) {}
