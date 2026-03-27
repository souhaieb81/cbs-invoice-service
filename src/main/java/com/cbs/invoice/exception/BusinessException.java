package com.cbs.invoice.exception;

/**
 * Exception thrown when a business rule is violated.
 */
public class BusinessException extends BaseException {

    /**
     * Creates a BusinessException with a specific error code.
     * 
     * @param errorCode the error code
     * @param args optional arguments for message placeholders
     */
    public BusinessException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    /**
     * Creates a BusinessException with a specific error code and cause.
     * 
     * @param errorCode the error code
     * @param cause the underlying cause
     * @param args optional arguments for message placeholders
     */
    public BusinessException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode, cause, args);
    }
}
