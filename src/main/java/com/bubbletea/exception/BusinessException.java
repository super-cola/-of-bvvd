package com.bubbletea.exception;

/**
 * A business rule violation (unknown id, wrong state, bad ice...). Services throw
 * it with the HTTP status and the machine-readable error code; the global error
 * handler will serialize it as an ApiError. Owned by member B, reused by A and C.
 */
public class BusinessException extends RuntimeException {

    private final int status;
    private final String error;

    public BusinessException(int status, String error, String message) {
        super(message);
        this.status = status;
        this.error = error;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }
}
