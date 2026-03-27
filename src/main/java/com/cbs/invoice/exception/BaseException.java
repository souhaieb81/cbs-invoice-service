package com.cbs.invoice.exception;

/**
 * Base exception class for all application exceptions.
 * Supports error codes and i18n message arguments.
 */
public abstract class BaseException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Object[] args;

    protected BaseException(ErrorCode errorCode, Object... args) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.args = args;
    }

    protected BaseException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.getDefaultMessage(), cause);
        this.errorCode = errorCode;
        this.args = args;
    }

    /**
     * Gets the error code.
     * 
     * @return the error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }

    /**
     * Gets the message arguments for i18n placeholders.
     * 
     * @return the arguments array
     */
    public Object[] getArgs() {
        return args;
    }

    /**
     * Gets the error code string.
     * 
     * @return the error code string
     */
    public String getCode() {
        return errorCode.getCode();
    }
}
