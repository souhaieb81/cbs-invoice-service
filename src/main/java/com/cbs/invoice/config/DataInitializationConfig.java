package com.cbs.invoice.config;

import com.cbs.invoice.util.database.DataPathManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;

/**
 * Handles loading of external SQL data files from the user-defined data path.
 * 
 * This allows users to provide custom data initialization scripts that are
 * loaded after the internal seed data. The external file is optional.
 * 
 * Expected file: {data-path}/custom-data.sql
 */
@Component
public class DataInitializationConfig {

    private static final Logger log = LoggerFactory.getLogger(DataInitializationConfig.class);
    private static final String CUSTOM_DATA_FILE = "custom-data.sql";

    private final DataSource dataSource;
    private final DataPathManager dataPathManager;

    public DataInitializationConfig(DataSource dataSource, DataPathManager dataPathManager) {
        this.dataSource = dataSource;
        this.dataPathManager = dataPathManager;
    }

    /**
     * Loads external custom data SQL file if it exists.
     * This runs after the application is fully started and internal data is loaded.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void loadExternalDataIfExists() {
        Path customDataPath = dataPathManager.getDataPath().resolve(CUSTOM_DATA_FILE);

        if (Files.exists(customDataPath)) {
            log.info("Found external data file: {}", customDataPath);
            executeExternalScript(customDataPath);
        } else {
            log.debug("No external data file found at: {}", customDataPath);
        }
    }

    /**
     * Executes an external SQL script file.
     */
    private void executeExternalScript(Path scriptPath) {
        try (Connection connection = dataSource.getConnection()) {
            Resource resource = new FileSystemResource(scriptPath.toFile());
            ScriptUtils.executeSqlScript(connection, resource);
            log.info("Successfully executed external data script: {}", scriptPath);
        } catch (Exception e) {
            log.error("Failed to execute external data script: {}", scriptPath, e);
            // Don't throw - allow application to continue even if custom script fails
        }
    }
}
