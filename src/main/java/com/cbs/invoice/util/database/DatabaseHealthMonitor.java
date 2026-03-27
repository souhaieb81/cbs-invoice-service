package com.cbs.invoice.util.database;

import com.cbs.invoice.dto.database.DatabaseHealthResponse;
import com.cbs.invoice.dto.database.MaintenanceResponse;
import com.cbs.invoice.dto.database.SizeEstimateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Component to monitor and manage database health, including size monitoring.
 * 
 * H2 Database Limits:
 * - Maximum database size: 4 TB (H2 internal limitation)
 * - NTFS maximum file size: 16 TB (not a concern for H2)
 * 
 * For an invoicing application, typical scenarios:
 * - 1 invoice ≈ 1-5 KB of data (with line items)
 * - 100,000 invoices ≈ 100-500 MB
 * - 1,000,000 invoices ≈ 1-5 GB
 * - 10,000,000 invoices ≈ 10-50 GB
 * 
 * WARNING: If your application expects to handle more than 1 million invoices
 * or the database exceeds 10 GB, consider:
 * 1. Data archiving strategy
 * 2. Database compaction (H2 SHUTDOWN COMPACT)
 * 3. Migration to client-server database (PostgreSQL)
 */
@Component
public class DatabaseHealthMonitor {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthMonitor.class);

    // Thresholds for warnings
    private static final long WARNING_SIZE_BYTES = 1L * 1024 * 1024 * 1024;  // 1 GB
    private static final long CRITICAL_SIZE_BYTES = 10L * 1024 * 1024 * 1024; // 10 GB
    
    private final DataPathManager dataPathManager;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseHealthMonitor(DataPathManager dataPathManager, JdbcTemplate jdbcTemplate) {
        this.dataPathManager = dataPathManager;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== Public API (Returns DTOs) ====================

    /**
     * Gets comprehensive database health information as a response DTO.
     */
    public DatabaseHealthResponse getDatabaseHealthResponse() {
        long dbFileSize = getDatabaseFileSize();
        long diskFreeSpace = dataPathManager.getDiskSpaceInfo().usableSpace();
        Map<String, Long> tableRowCounts = getTableRowCounts();
        
        DatabaseHealthStatus status = determineHealthStatus(dbFileSize, diskFreeSpace);
        long totalRows = tableRowCounts.values().stream().mapToLong(Long::longValue).sum();
        
        return new DatabaseHealthResponse(
                status.name(),
                dbFileSize,
                formatBytes(dbFileSize),
                diskFreeSpace,
                formatBytes(diskFreeSpace),
                tableRowCounts,
                totalRows,
                getHealthRecommendations(status, dbFileSize)
        );
    }

    /**
     * Estimates the database size after a given number of additional invoices.
     * Returns a response DTO ready for the API.
     */
    public SizeEstimateResponse getSizeEstimateResponse(long additionalInvoices) {
        long currentSize = getDatabaseFileSize();
        long estimatedGrowth = additionalInvoices * 3 * 1024; // 3 KB per invoice
        long estimatedTotalSize = currentSize + estimatedGrowth;
        
        boolean willExceedWarning = estimatedTotalSize >= WARNING_SIZE_BYTES;
        boolean willExceedCritical = estimatedTotalSize >= CRITICAL_SIZE_BYTES;
        
        return new SizeEstimateResponse(
                additionalInvoices,
                currentSize,
                formatBytes(currentSize),
                estimatedGrowth,
                formatBytes(estimatedGrowth),
                estimatedTotalSize,
                formatBytes(estimatedTotalSize),
                willExceedWarning,
                willExceedCritical
        );
    }

    /**
     * Runs H2 database compaction and returns a response DTO.
     */
    public MaintenanceResponse compactDatabaseWithResponse() {
        log.info("Starting database compaction...");
        try {
            long sizeBefore = getDatabaseFileSize();
            jdbcTemplate.execute("SHUTDOWN COMPACT");
            long sizeAfter = getDatabaseFileSize();
            
            log.info("Database compaction completed successfully");
            return new MaintenanceResponse(
                    true,
                    "Database compaction completed successfully",
                    sizeBefore,
                    sizeAfter,
                    sizeBefore - sizeAfter
            );
        } catch (Exception e) {
            log.error("Database compaction failed: {}", e.getMessage(), e);
            return new MaintenanceResponse(
                    false,
                    "Database compaction failed: " + e.getMessage(),
                    0, 0, 0
            );
        }
    }

    // ==================== Internal Methods ====================

    /**
     * Gets comprehensive database health information.
     * @deprecated Use {@link #getDatabaseHealthResponse()} instead
     */
    @Deprecated
    public DatabaseHealthInfo getDatabaseHealth() {
        long dbFileSize = getDatabaseFileSize();
        long diskFreeSpace = dataPathManager.getDiskSpaceInfo().usableSpace();
        Map<String, Long> tableRowCounts = getTableRowCounts();
        
        DatabaseHealthStatus status = determineHealthStatus(dbFileSize, diskFreeSpace);
        
        return new DatabaseHealthInfo(
                dbFileSize,
                diskFreeSpace,
                status,
                tableRowCounts,
                getHealthRecommendations(status, dbFileSize)
        );
    }

    /**
     * Gets the size of the H2 database file in bytes.
     */
    public long getDatabaseFileSize() {
        Path dbPath = dataPathManager.getDatabasePath();
        
        // H2 creates files with .mv.db extension
        Path mvDbFile = Path.of(dbPath.toString() + ".mv.db");
        Path traceFile = Path.of(dbPath.toString() + ".trace.db");
        
        long totalSize = 0;
        
        try {
            if (Files.exists(mvDbFile)) {
                totalSize += Files.size(mvDbFile);
            }
            if (Files.exists(traceFile)) {
                totalSize += Files.size(traceFile);
            }
        } catch (IOException e) {
            log.warn("Could not determine database file size: {}", e.getMessage());
        }
        
        return totalSize;
    }

    /**
     * Gets row counts for all tables.
     */
    public Map<String, Long> getTableRowCounts() {
        Map<String, Long> counts = new HashMap<>();
        
        try {
            // Get all table names from H2
            var tables = jdbcTemplate.queryForList(
                    "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC'",
                    String.class
            );
            
            for (String table : tables) {
                try {
                    Long count = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM " + table,
                            Long.class
                    );
                    counts.put(table, count != null ? count : 0L);
                } catch (Exception e) {
                    log.warn("Could not count rows in table {}: {}", table, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("Could not retrieve table information: {}", e.getMessage());
        }
        
        return counts;
    }

    /**
     * Determines the health status based on database size and disk space.
     */
    private DatabaseHealthStatus determineHealthStatus(long dbSize, long diskFreeSpace) {
        // Check if disk space is critically low
        if (diskFreeSpace < 100 * 1024 * 1024) { // Less than 100 MB
            return DatabaseHealthStatus.CRITICAL;
        }
        
        // Check database size thresholds
        if (dbSize >= CRITICAL_SIZE_BYTES) {
            return DatabaseHealthStatus.CRITICAL;
        } else if (dbSize >= WARNING_SIZE_BYTES) {
            return DatabaseHealthStatus.WARNING;
        }
        
        return DatabaseHealthStatus.HEALTHY;
    }

    /**
     * Gets recommendations based on health status.
     */
    private String getHealthRecommendations(DatabaseHealthStatus status, long dbSize) {
        return switch (status) {
            case HEALTHY -> "Database is healthy. No action required.";
            case WARNING -> """
                    Database size is approaching recommended limits.
                    Consider:
                    1. Archiving old invoices (older than 2 years)
                    2. Running database compaction: SHUTDOWN COMPACT
                    3. Reviewing if all data is necessary
                    """;
            case CRITICAL -> """
                    DATABASE SIZE IS CRITICAL!
                    Immediate action required:
                    1. Archive old data immediately
                    2. Consider migrating to PostgreSQL for larger datasets
                    3. Run database compaction
                    4. Check disk space availability
                    """;
        };
    }

    /**
     * Runs H2 database compaction to reduce file size.
     * This should be run during maintenance windows as it requires exclusive access.
     * @deprecated Use {@link #compactDatabaseWithResponse()} instead
     */
    @Deprecated
    public void compactDatabase() {
        log.info("Starting database compaction...");
        try {
            jdbcTemplate.execute("SHUTDOWN COMPACT");
            log.info("Database compaction completed successfully");
        } catch (Exception e) {
            log.error("Database compaction failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to compact database", e);
        }
    }

    /**
     * Estimates the database size after a given number of additional invoices.
     * Uses average of 3 KB per invoice (including line items and related data).
     * @deprecated Use {@link #getSizeEstimateResponse(long)} instead
     */
    @Deprecated
    public SizeEstimate estimateFutureSize(long additionalInvoices) {
        long currentSize = getDatabaseFileSize();
        long estimatedGrowth = additionalInvoices * 3 * 1024; // 3 KB per invoice
        long estimatedTotalSize = currentSize + estimatedGrowth;
        
        boolean willExceedWarning = estimatedTotalSize >= WARNING_SIZE_BYTES;
        boolean willExceedCritical = estimatedTotalSize >= CRITICAL_SIZE_BYTES;
        
        return new SizeEstimate(
                currentSize,
                estimatedGrowth,
                estimatedTotalSize,
                willExceedWarning,
                willExceedCritical
        );
    }

    // ==================== Utility Methods ====================

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    // ==================== Inner Types ====================

    /**
     * Health status enumeration.
     */
    public enum DatabaseHealthStatus {
        HEALTHY,    // All good
        WARNING,    // Approaching limits
        CRITICAL    // Immediate action required
    }

    /**
     * Record containing complete database health information.
     */
    public record DatabaseHealthInfo(
            long databaseSizeBytes,
            long diskFreeSpaceBytes,
            DatabaseHealthStatus status,
            Map<String, Long> tableRowCounts,
            String recommendations
    ) {
        public String getDatabaseSizeFormatted() {
            return formatBytes(databaseSizeBytes);
        }

        public String getDiskFreeSpaceFormatted() {
            return formatBytes(diskFreeSpaceBytes);
        }

        public long getTotalRows() {
            return tableRowCounts.values().stream().mapToLong(Long::longValue).sum();
        }

        private static String formatBytes(long bytes) {
            if (bytes < 1024) return bytes + " B";
            if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
            if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
            return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
        }
    }

    /**
     * Record for size estimation results.
     */
    public record SizeEstimate(
            long currentSizeBytes,
            long estimatedGrowthBytes,
            long estimatedTotalBytes,
            boolean willExceedWarningThreshold,
            boolean willExceedCriticalThreshold
    ) {}
}
