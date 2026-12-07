package com.bubbletea.exception;

/**
 * The single JSON error shape returned by the API:
 * { "status": 400, "error": "ICE_NOT_ALLOWED", "message": "..." }.
 * A @RestControllerAdvice (session 2) converts every exception into this shape.
 */
public record ApiError(int status, String error, String message) {
}
