package com.cbs.invoice.exception;

/**
 * Enumeration of all error codes used in the application.
 * Each error code corresponds to a message key in the i18n properties files.
 */
public enum ErrorCode {

    // ===========================================
    // GENERAL ERRORS (GEN)
    // ===========================================
    GEN_INTERNAL_ERROR("GEN_001", "Internal server error"),
    GEN_VALIDATION_ERROR("GEN_002", "Validation error"),
    GEN_INVALID_REQUEST("GEN_003", "Invalid request"),

    // ===========================================
    // RESOURCE ERRORS (RES)
    // ===========================================
    RES_NOT_FOUND("RES_001", "Resource not found"),
    RES_ALREADY_EXISTS("RES_002", "Resource already exists"),

    // ===========================================
    // CLIENT ERRORS (CUS)
    // ===========================================
    CUS_NOT_FOUND_BY_ID("CUS_001", "Client not found by ID"),
    CUS_NOT_FOUND_BY_CODE("CUS_002", "Client not found by code"),
    CUS_CODE_ALREADY_EXISTS("CUS_003", "Client code already exists"),
    CUS_HAS_INVOICES("CUS_004", "Client has associated invoices"),

    // ===========================================
    // INVOICE ERRORS (INV)
    // ===========================================
    INV_NOT_FOUND_BY_ID("INV_001", "Invoice not found by ID"),
    INV_NOT_FOUND_BY_NUMBER("INV_002", "Invoice not found by number"),
    INV_INVALID_AMOUNT("INV_004", "Invalid invoice amount"),
    INV_DEPOSIT_EXCEEDS_AMOUNT("INV_005", "Deposit exceeds total amount"),

    // ===========================================
    // PAYMENT STATUS ERRORS (PST)
    // ===========================================
    PST_NOT_FOUND_BY_ID("PST_001", "Payment status not found by ID"),
    PST_NOT_FOUND_BY_CODE("PST_002", "Payment status not found by code"),

    // ===========================================
    // PAYMENT METHOD ERRORS (PMT)
    // ===========================================
    PMT_NOT_FOUND_BY_ID("PMT_001", "Payment method not found by ID"),
    PMT_NOT_FOUND_BY_CODE("PMT_002", "Payment method not found by code"),

    // ===========================================
    // ADMIN ERRORS (ADM)
    // ===========================================
    ADM_CANNOT_DELETE_ADMIN("ADM_001", "Cannot delete the admin account"),
    ADM_INVALID_PASSWORD("ADM_002", "Password must be at least 8 characters");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    /**
     * Gets the error code (e.g., "CUS_001").
     * 
     * @return the error code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets the default message (fallback if i18n not available).
     * 
     * @return the default message
     */
    public String getDefaultMessage() {
        return defaultMessage;
    }

    /**
     * Gets the message key for i18n properties (e.g., "CUS_001").
     * 
     * @return the message key
     */
    public String getMessageKey() {
        return code;
    }

    @Override
    public String toString() {
        return code;
    }
}
