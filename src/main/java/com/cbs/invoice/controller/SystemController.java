package com.cbs.invoice.controller;

import com.cbs.invoice.dto.database.*;
import com.cbs.invoice.util.database.DataPathManager;
import com.cbs.invoice.util.database.DatabaseHealthMonitor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for system information and database health monitoring.
 * Provides endpoints for the UI to display system status and health information.
 * 
 * This controller is intentionally thin - all business logic and response
 * building is delegated to the service layer.
 */
@RestController
@RequestMapping("/api/invoices/system")
public class SystemController {

    private final DatabaseHealthMonitor databaseHealthMonitor;
    private final DataPathManager dataPathManager;

    public SystemController(DatabaseHealthMonitor databaseHealthMonitor, DataPathManager dataPathManager) {
        this.databaseHealthMonitor = databaseHealthMonitor;
        this.dataPathManager = dataPathManager;
    }

    // ==================== Database Health Endpoints ====================

    /**
     * Get comprehensive database health information.
     */
    @GetMapping("/health/database")
    public ResponseEntity<DatabaseHealthResponse> getDatabaseHealth() {
        return ResponseEntity.ok(databaseHealthMonitor.getDatabaseHealthResponse());
    }

    /**
     * Get database size estimate for future growth.
     */
    @GetMapping("/health/database/estimate")
    public ResponseEntity<SizeEstimateResponse> estimateDatabaseSize(
            @RequestParam(defaultValue = "10000") long additionalInvoices) {
        return ResponseEntity.ok(databaseHealthMonitor.getSizeEstimateResponse(additionalInvoices));
    }

    /**
     * Get table statistics (row counts per table).
     */
    @GetMapping("/health/database/tables")
    public ResponseEntity<Map<String, Long>> getTableStatistics() {
        return ResponseEntity.ok(databaseHealthMonitor.getTableRowCounts());
    }

    // ==================== Data Path Endpoints ====================

    /**
     * Get data path configuration information.
     */
    @GetMapping("/config/data-path")
    public ResponseEntity<DataPathResponse> getDataPathInfo() {
        return ResponseEntity.ok(dataPathManager.getDataPathResponse());
    }

    /**
     * Get information about database files that would be migrated.
     */
    @GetMapping("/config/data-path/files")
    public ResponseEntity<DataFilesResponse> getDataFiles() {
        return ResponseEntity.ok(dataPathManager.getDataFilesResponse());
    }

    /**
     * Update the data path configuration with automatic data migration.
     */
    @PutMapping("/config/data-path")
    public ResponseEntity<DataPathMigrationResponse> updateDataPath(@RequestBody DataPathUpdateRequest request) {
        DataPathMigrationResponse response = dataPathManager.updateDataPathResponse(
                request.newPath(),
                request.shouldMigrateData()
        );
        
        if (response.success()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Reset the data path to the default location.
     */
    @PostMapping("/config/data-path/reset")
    public ResponseEntity<DataPathMigrationResponse> resetDataPath(
            @RequestParam(defaultValue = "true") boolean migrateData) {
        return ResponseEntity.ok(dataPathManager.resetDataPathResponse(migrateData));
    }

    // ==================== Maintenance Endpoints ====================

    /**
     * Trigger database compaction (maintenance operation).
     */
    @PostMapping("/maintenance/compact")
    public ResponseEntity<MaintenanceResponse> compactDatabase() {
        MaintenanceResponse response = databaseHealthMonitor.compactDatabaseWithResponse();
        
        if (response.success()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
