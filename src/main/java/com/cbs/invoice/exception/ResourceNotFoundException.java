package com.cbs.invoice.exception;

/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends BaseException {

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    /**
     * Creates a ResourceNotFoundException with a specific error code.
     * 
     * @param errorCode the error code
     * @param fieldValue the value that was not found
     */
    public ResourceNotFoundException(ErrorCode errorCode, Object fieldValue) {
        super(errorCode, fieldValue);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = fieldValue;
    }

    /**
     * Creates a ResourceNotFoundException with resource details.
     * Uses a generic error code.
     * 
     * @param resourceName the name of the resource
     * @param fieldName the field name used for lookup
     * @param fieldValue the value that was not found
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCode.RES_NOT_FOUND, fieldValue);
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getFieldValue() {
        return fieldValue;
    }
}
