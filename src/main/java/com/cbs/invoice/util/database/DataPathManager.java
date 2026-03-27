package com.cbs.invoice.util.database;

import com.cbs.invoice.dto.database.DataFilesResponse;
import com.cbs.invoice.dto.database.DataPathMigrationResponse;
import com.cbs.invoice.dto.database.DataPathResponse;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Component for managing the application data path.
 * 
 * Handles:
 * - Resolving the data path based on configuration priority
 * - Data migration when user changes the data location
 * - Reading/writing user configuration file
 * - Disk space monitoring
 * 
 * The data path is resolved in the following priority order:
 * 1. Command line argument: --cbs.data.path=/path/to/data
 * 2. System property: -Dcbs.data.path=/path/to/data
 * 3. Environment variable: CBS_DATA_PATH
 * 4. User config file: %USERPROFILE%\AppData\Local\CBS\config.properties (data.path=...)
 * 5. Default location (Windows): %USERPROFILE%\AppData\Local\CBS\InvoiceService\data
 * 
 * This ensures the database and other persistent files are stored outside
 * the application installation directory, preventing data loss during updates.
 * 
 * Users can change their data location via:
 * - The JavaFX settings UI (which calls updateDataPathWithMigration())
 * - Manually editing the config.properties file
 * - Setting an environment variable CBS_DATA_PATH
 */
@Component
public class DataPathManager {

    private static final Logger log = LoggerFactory.getLogger(DataPathManager.class);

    private static final String DEFAULT_DATA_FOLDER = "AppData/Local/CBS/InvoiceService/data";
    private static final String CONFIG_FOLDER = "AppData/Local/CBS";
    private static final String CONFIG_FILE_NAME = "config.properties";
    private static final String DATA_PATH_KEY = "data.path";

    // Database file patterns
    private static final String DB_MAIN_FILE = "cbs_invoice_db.mv.db";
    private static final String DB_TRACE_FILE = "cbs_invoice_db.trace.db";
    private static final String DB_LOCK_FILE = "cbs_invoice_db.lock.db";
    private static final String BACKUPS_FOLDER = "backups";

    @Value("${cbs.data.path:${CBS_DATA_PATH:}}")
    private String configuredDataPath;

    private Path resolvedDataPath;
    private Path configFilePath;

    @PostConstruct
    public void init() {
        initConfigFilePath();
        resolvedDataPath = resolveDataPath();
        ensureDataDirectoryExists();
        logDataPathInfo();
    }

    // ==================== Public API (Returns DTOs) ====================

    /**
     * Gets data path configuration information as a response DTO.
     */
    public DataPathResponse getDataPathResponse() {
        DiskSpaceInfo diskInfo = getDiskSpaceInfo();
        
        return new DataPathResponse(
                resolvedDataPath.toString(),
                getDatabasePath().toString(),
                getBackupPath().toString(),
                diskInfo.totalSpace(),
                diskInfo.getTotalSpaceGB(),
                diskInfo.usableSpace(),
                diskInfo.getUsableSpaceGB(),
                diskInfo.getUsedPercentage(),
                hasSufficientDiskSpace(),
                hasCustomDataPath(),
                getDefaultDataPath().toString(),
                configFilePath.toString()
        );
    }

    /**
     * Gets information about database files that would be migrated as a response DTO.
     */
    public DataFilesResponse getDataFilesResponse() {
        List<DatabaseFileInfo> files = getDatabaseFiles();
        long totalSize = getTotalDataSize();
        
        List<DataFilesResponse.DataFileInfo> fileInfos = files.stream()
                .map(f -> new DataFilesResponse.DataFileInfo(
                        f.fileName(),
                        f.fullPath(),
                        f.sizeBytes(),
                        f.getSizeFormatted(),
                        f.lastModified().toString()
                ))
                .toList();
        
        return new DataFilesResponse(fileInfos, totalSize, formatBytes(totalSize));
    }

    /**
     * Updates the data path with migration and returns a response DTO.
     * 
     * @param newPath The new data path
     * @param migrateData Whether to migrate existing data
     * @return Response DTO with migration results
     */
    public DataPathMigrationResponse updateDataPathResponse(String newPath, boolean migrateData) {
        if (newPath == null || newPath.isBlank()) {
            return new DataPathMigrationResponse(
                    false,
                    "Data path cannot be empty",
                    null,
                    0,
                    0,
                    null,
                    false
            );
        }
        
        DataMigrationResult result = updateDataPathWithMigration(newPath, migrateData);
        
        return new DataPathMigrationResponse(
                result.success(),
                result.message(),
                result.newPath(),
                result.filesCopied(),
                result.bytesCopied(),
                formatBytes(result.bytesCopied()),
                result.success()
        );
    }

    /**
     * Resets the data path to default location and returns a response DTO.
     * 
     * @param migrateData Whether to migrate existing data to default location
     * @return Response DTO with migration results
     */
    public DataPathMigrationResponse resetDataPathResponse(boolean migrateData) {
        if (migrateData) {
            DataMigrationResult result = updateDataPathWithMigration(
                    getDefaultDataPath().toString(),
                    true
            );
            
            return new DataPathMigrationResponse(
                    result.success(),
                    result.success() 
                            ? "Data path reset to default and data migrated. Please restart the application."
                            : result.message(),
                    getDefaultDataPath().toString(),
                    result.filesCopied(),
                    result.bytesCopied(),
                    formatBytes(result.bytesCopied()),
                    true
            );
        } else {
            boolean success = resetToDefaultPath();
            
            return new DataPathMigrationResponse(
                    success,
                    success 
                            ? "Data path reset to default. WARNING: Existing data was NOT migrated. Restart required."
                            : "Failed to reset data path configuration.",
                    getDefaultDataPath().toString(),
                    0,
                    0,
                    "0 B",
                    true
            );
        }
    }

    // ==================== Path Resolution ====================

    /**
     * Initializes the path to the user's config file.
     */
    private void initConfigFilePath() {
        String userHome = System.getProperty("user.home");
        configFilePath = Paths.get(userHome, CONFIG_FOLDER, CONFIG_FILE_NAME);
    }

    /**
     * Resolves the data path based on configuration priority:
     * 1. Spring property/env variable (cbs.data.path or CBS_DATA_PATH)
     * 2. User's config.properties file
     * 3. Default location
     */
    private Path resolveDataPath() {
        // Priority 1: Command line / System property / Environment variable
        if (configuredDataPath != null && !configuredDataPath.isBlank()) {
            log.info("Using data path from system configuration: {}", configuredDataPath);
            return Paths.get(configuredDataPath).toAbsolutePath().normalize();
        }
        
        // Priority 2: User's config.properties file
        String userConfiguredPath = readDataPathFromConfigFile();
        if (userConfiguredPath != null && !userConfiguredPath.isBlank()) {
            Path path = Paths.get(userConfiguredPath).toAbsolutePath().normalize();
            if (isValidDataPath(path)) {
                log.info("Using data path from user config file: {}", path);
                return path;
            } else {
                log.warn("Invalid data path in config file: {}. Using default.", userConfiguredPath);
            }
        }
        
        // Priority 3: Default location
        String userHome = System.getProperty("user.home");
        Path defaultPath = Paths.get(userHome, DEFAULT_DATA_FOLDER).toAbsolutePath().normalize();
        log.info("Using default data path: {}", defaultPath);
        return defaultPath;
    }

    /**
     * Reads the data path from the user's config file if it exists.
     */
    private String readDataPathFromConfigFile() {
        if (!Files.exists(configFilePath)) {
            return null;
        }
        
        try (InputStream is = Files.newInputStream(configFilePath)) {
            Properties props = new Properties();
            props.load(is);
            return props.getProperty(DATA_PATH_KEY);
        } catch (IOException e) {
            log.warn("Could not read config file {}: {}", configFilePath, e.getMessage());
            return null;
        }
    }

    /**
     * Validates that a path can be used as a data directory.
     */
    private boolean isValidDataPath(Path path) {
        try {
            // Check if parent directory exists or can be created
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                // Try to check if we could create it (parent of parent must exist)
                Path grandParent = parent.getParent();
                if (grandParent != null && !Files.exists(grandParent)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Ensures the data directory exists, creating it if necessary.
     */
    private void ensureDataDirectoryExists() {
        try {
            if (!Files.exists(resolvedDataPath)) {
                Files.createDirectories(resolvedDataPath);
                log.info("Created data directory: {}", resolvedDataPath);
            }
        } catch (IOException e) {
            log.error("Failed to create data directory: {}", resolvedDataPath, e);
            throw new RuntimeException("Cannot create data directory: " + resolvedDataPath, e);
        }
    }

    /**
     * Logs information about the data path configuration.
     */
    private void logDataPathInfo() {
        log.info("=======================================================");
        log.info("CBS Invoice Service - Data Path Configuration");
        log.info("=======================================================");
        log.info("Data Path: {}", resolvedDataPath);
        log.info("Database File: {}/{}", resolvedDataPath, DB_MAIN_FILE);
        
        try {
            long freeSpace = Files.getFileStore(resolvedDataPath).getUsableSpace();
            long totalSpace = Files.getFileStore(resolvedDataPath).getTotalSpace();
            log.info("Disk Space: {} GB free of {} GB total", 
                    freeSpace / (1024 * 1024 * 1024),
                    totalSpace / (1024 * 1024 * 1024));
        } catch (IOException e) {
            log.warn("Could not determine disk space: {}", e.getMessage());
        }
        log.info("=======================================================");
    }

    // ==================== Data Migration ====================

    /**
     * Updates the user's preferred data path, migrates existing data, and saves to config file.
     * This method is called by the JavaFX UI when the user changes the data location.
     * 
     * The migration process:
     * 1. Validates the new path
     * 2. Creates the new directory if needed
     * 3. Copies all database files from current location to new location
     * 4. Saves the new path to config file
     * 5. Application restart is required for changes to take effect
     * 
     * @param newPath The new data path chosen by the user
     * @param migrateData Whether to copy existing data to the new location
     * @return DataMigrationResult containing success status and details
     */
    public DataMigrationResult updateDataPathWithMigration(String newPath, boolean migrateData) {
        if (newPath == null || newPath.isBlank()) {
            return new DataMigrationResult(false, "Data path cannot be empty", null, 0, 0);
        }
        
        Path targetPath = Paths.get(newPath).toAbsolutePath().normalize();
        
        // Check if it's the same path
        if (targetPath.equals(resolvedDataPath)) {
            return new DataMigrationResult(false, "New path is the same as current path", null, 0, 0);
        }
        
        if (!isValidDataPath(targetPath)) {
            return new DataMigrationResult(false, "Invalid data path: " + newPath, null, 0, 0);
        }
        
        try {
            // Create target directory
            Files.createDirectories(targetPath);
            
            int filesCopied = 0;
            long bytesCopied = 0;
            
            // Migrate data if requested and source has data
            if (migrateData && Files.exists(resolvedDataPath)) {
                DataMigrationResult migrationResult = migrateDataFiles(resolvedDataPath, targetPath);
                if (!migrationResult.success()) {
                    return migrationResult;
                }
                filesCopied = migrationResult.filesCopied();
                bytesCopied = migrationResult.bytesCopied();
            }
            
            // Save the new path to config file
            boolean configSaved = saveDataPathToConfig(targetPath);
            if (!configSaved) {
                return new DataMigrationResult(false, 
                        "Data copied but failed to save configuration. Please set data.path manually in: " + configFilePath, 
                        targetPath.toString(), filesCopied, bytesCopied);
            }
            
            String message = migrateData && filesCopied > 0 
                    ? String.format("Successfully migrated %d files (%.2f MB) to new location. Restart required.", 
                            filesCopied, bytesCopied / (1024.0 * 1024.0))
                    : "Data path updated successfully. Restart required.";
            
            log.info("Data path updated to: {} with migration={}, files={}, bytes={}", 
                    targetPath, migrateData, filesCopied, bytesCopied);
            
            return new DataMigrationResult(true, message, targetPath.toString(), filesCopied, bytesCopied);
            
        } catch (IOException e) {
            log.error("Failed to update data path: {}", e.getMessage(), e);
            return new DataMigrationResult(false, "Failed to update data path: " + e.getMessage(), null, 0, 0);
        }
    }

    /**
     * Migrates (copies) all data files from source to target directory.
     */
    private DataMigrationResult migrateDataFiles(Path source, Path target) {
        int filesCopied = 0;
        long bytesCopied = 0;
        
        try {
            // List of database file patterns to migrate
            String[] dbFilePatterns = { DB_MAIN_FILE, DB_TRACE_FILE, DB_LOCK_FILE };
            
            for (String pattern : dbFilePatterns) {
                Path sourceFile = source.resolve(pattern);
                if (Files.exists(sourceFile)) {
                    Path targetFile = target.resolve(pattern);
                    
                    // Skip lock files - they shouldn't be copied
                    if (pattern.endsWith(".lock.db")) {
                        log.warn("Skipping lock file: {}. Ensure the application is not running.", sourceFile);
                        continue;
                    }
                    
                    log.info("Copying {} to {}", sourceFile, targetFile);
                    Files.copy(sourceFile, targetFile, 
                            StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.COPY_ATTRIBUTES);
                    
                    filesCopied++;
                    bytesCopied += Files.size(targetFile);
                }
            }
            
            // Also copy the backups folder if it exists
            Path sourceBackups = source.resolve(BACKUPS_FOLDER);
            if (Files.exists(sourceBackups) && Files.isDirectory(sourceBackups)) {
                Path targetBackups = target.resolve(BACKUPS_FOLDER);
                Files.createDirectories(targetBackups);
                
                try (var stream = Files.walk(sourceBackups)) {
                    for (Path sourceBackupFile : stream.filter(Files::isRegularFile).toList()) {
                        Path relativePath = sourceBackups.relativize(sourceBackupFile);
                        Path targetBackupFile = targetBackups.resolve(relativePath);
                        
                        // Create parent directories if needed
                        Files.createDirectories(targetBackupFile.getParent());
                        
                        Files.copy(sourceBackupFile, targetBackupFile,
                                StandardCopyOption.REPLACE_EXISTING,
                                StandardCopyOption.COPY_ATTRIBUTES);
                        
                        filesCopied++;
                        bytesCopied += Files.size(targetBackupFile);
                        log.info("Copied backup file: {}", relativePath);
                    }
                }
            }
            
            return new DataMigrationResult(true, "Migration successful", target.toString(), filesCopied, bytesCopied);
            
        } catch (IOException e) {
            log.error("Failed to migrate data files: {}", e.getMessage(), e);
            return new DataMigrationResult(false, "Failed to migrate data files: " + e.getMessage(), null, filesCopied, bytesCopied);
        }
    }

    /**
     * Saves the data path to the config file.
     */
    private boolean saveDataPathToConfig(Path path) {
        try {
            // Ensure config directory exists
            Files.createDirectories(configFilePath.getParent());
            
            // Load existing properties or create new
            Properties props = new Properties();
            if (Files.exists(configFilePath)) {
                try (InputStream is = Files.newInputStream(configFilePath)) {
                    props.load(is);
                }
            }
            
            // Update the data path
            props.setProperty(DATA_PATH_KEY, path.toString());
            
            // Save to file
            try (OutputStream os = Files.newOutputStream(configFilePath)) {
                props.store(os, "CBS Invoice Service User Configuration\n" +
                        "This file stores user preferences for the CBS Invoice Service.\n" +
                        "Modify 'data.path' to change where the database is stored.");
            }
            
            return true;
        } catch (IOException e) {
            log.error("Failed to save config file: {}", e.getMessage());
            return false;
        }
    }

    // ==================== File Information ====================

    /**
     * Gets the list of database files in the current data directory.
     * Useful for showing the user what will be migrated.
     */
    public List<DatabaseFileInfo> getDatabaseFiles() {
        List<DatabaseFileInfo> files = new ArrayList<>();
        
        if (!Files.exists(resolvedDataPath)) {
            return files;
        }
        
        String[] dbFilePatterns = { DB_MAIN_FILE, DB_TRACE_FILE };
        
        for (String pattern : dbFilePatterns) {
            Path file = resolvedDataPath.resolve(pattern);
            if (Files.exists(file)) {
                try {
                    files.add(new DatabaseFileInfo(
                            pattern,
                            file.toString(),
                            Files.size(file),
                            Files.getLastModifiedTime(file).toInstant()
                    ));
                } catch (IOException e) {
                    log.warn("Could not get info for file: {}", file);
                }
            }
        }
        
        // Add backup files count
        Path backupsDir = resolvedDataPath.resolve(BACKUPS_FOLDER);
        if (Files.exists(backupsDir)) {
            try (var stream = Files.walk(backupsDir)) {
                long backupCount = stream.filter(Files::isRegularFile).count();
                long backupSize = Files.walk(backupsDir)
                        .filter(Files::isRegularFile)
                        .mapToLong(p -> {
                            try { return Files.size(p); } 
                            catch (IOException e) { return 0; }
                        })
                        .sum();
                
                if (backupCount > 0) {
                    files.add(new DatabaseFileInfo(
                            "backups (" + backupCount + " files)",
                            backupsDir.toString(),
                            backupSize,
                            Files.getLastModifiedTime(backupsDir).toInstant()
                    ));
                }
            } catch (IOException e) {
                log.warn("Could not get backup files info");
            }
        }
        
        return files;
    }

    /**
     * Gets the total size of all data files that would be migrated.
     */
    public long getTotalDataSize() {
        return getDatabaseFiles().stream()
                .mapToLong(DatabaseFileInfo::sizeBytes)
                .sum();
    }

    // ==================== Configuration Management ====================

    /**
     * Gets the path to the user's config file.
     * Can be used by the JavaFX app to show the user where their settings are stored.
     */
    public Path getConfigFilePath() {
        return configFilePath;
    }

    /**
     * Checks if the user has a custom data path configured.
     */
    public boolean hasCustomDataPath() {
        String userPath = readDataPathFromConfigFile();
        return userPath != null && !userPath.isBlank();
    }

    /**
     * Resets the data path to the default location.
     * Removes the custom path from the config file.
     */
    public boolean resetToDefaultPath() {
        if (!Files.exists(configFilePath)) {
            return true;
        }
        
        try {
            Properties props = new Properties();
            try (InputStream is = Files.newInputStream(configFilePath)) {
                props.load(is);
            }
            
            props.remove(DATA_PATH_KEY);
            
            try (OutputStream os = Files.newOutputStream(configFilePath)) {
                props.store(os, "CBS Invoice Service User Configuration");
            }
            
            log.info("Data path reset to default. Restart required.");
            return true;
            
        } catch (IOException e) {
            log.error("Failed to reset data path: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets the default data path (without considering user configuration).
     */
    public Path getDefaultDataPath() {
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, DEFAULT_DATA_FOLDER).toAbsolutePath().normalize();
    }

    // ==================== Path Getters ====================

    /**
     * Returns the resolved data path.
     */
    public Path getDataPath() {
        return resolvedDataPath;
    }

    /**
     * Returns the path to the database file (without extension).
     */
    public Path getDatabasePath() {
        return resolvedDataPath.resolve("cbs_invoice_db");
    }

    /**
     * Returns the path to the backup directory.
     */
    public Path getBackupPath() {
        return resolvedDataPath.resolve(BACKUPS_FOLDER);
    }

    // ==================== Disk Space ====================

    /**
     * Checks if there is sufficient disk space (minimum 100MB).
     */
    public boolean hasSufficientDiskSpace() {
        try {
            long freeSpace = Files.getFileStore(resolvedDataPath).getUsableSpace();
            return freeSpace > 100 * 1024 * 1024; // 100 MB minimum
        } catch (IOException e) {
            log.warn("Could not check disk space: {}", e.getMessage());
            return true; // Assume OK if we can't check
        }
    }

    /**
     * Returns disk space information.
     */
    public DiskSpaceInfo getDiskSpaceInfo() {
        try {
            var fileStore = Files.getFileStore(resolvedDataPath);
            return new DiskSpaceInfo(
                    fileStore.getTotalSpace(),
                    fileStore.getUsableSpace(),
                    fileStore.getUnallocatedSpace()
            );
        } catch (IOException e) {
            log.warn("Could not get disk space info: {}", e.getMessage());
            return new DiskSpaceInfo(0, 0, 0);
        }
    }

    // ==================== DTOs / Records ====================

    /**
     * Record for data migration results.
     */
    public record DataMigrationResult(
            boolean success,
            String message,
            String newPath,
            int filesCopied,
            long bytesCopied
    ) {}

    /**
     * Record for database file information.
     */
    public record DatabaseFileInfo(
            String fileName,
            String fullPath,
            long sizeBytes,
            Instant lastModified
    ) {
        public String getSizeFormatted() {
            if (sizeBytes < 1024) return sizeBytes + " B";
            if (sizeBytes < 1024 * 1024) return String.format("%.2f KB", sizeBytes / 1024.0);
            if (sizeBytes < 1024 * 1024 * 1024) return String.format("%.2f MB", sizeBytes / (1024.0 * 1024));
            return String.format("%.2f GB", sizeBytes / (1024.0 * 1024 * 1024));
        }
    }

    /**
     * Record to hold disk space information.
     */
    public record DiskSpaceInfo(long totalSpace, long usableSpace, long unallocatedSpace) {
        
        public long getTotalSpaceGB() {
            return totalSpace / (1024 * 1024 * 1024);
        }

        public long getUsableSpaceGB() {
            return usableSpace / (1024 * 1024 * 1024);
        }

        public double getUsedPercentage() {
            if (totalSpace == 0) return 0;
            return ((double) (totalSpace - usableSpace) / totalSpace) * 100;
        }
    }

    // ==================== Utility Methods ====================

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
