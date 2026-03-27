package com.cbs.invoice.exception;

/**
 * Exception thrown when attempting to create a resource that already exists.
 */
public class DuplicateResourceException extends BaseException {

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    /**
     * Creates a DuplicateResourceException with a specific error code.
     * 
     * @param errorCode the error code
     * @param fieldValue the duplicate value
     */
    public DuplicateResourceException(ErrorCode errorCode, Object fieldValue) {
        super(errorCode, fieldValue);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = fieldValue;
    }

    /**
     * Creates a DuplicateResourceException with resource details.
     * Uses a generic error code.
     * 
     * @param resourceName the name of the resource
     * @param fieldName the field name with duplicate
     * @param fieldValue the duplicate value
     */
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCode.RES_ALREADY_EXISTS, fieldValue);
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
