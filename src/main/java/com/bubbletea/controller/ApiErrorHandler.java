package com.bubbletea.controller;

import com.bubbletea.exception.ApiError;
import com.bubbletea.exception.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * The single error handler of the API (owned by member B). It covers every
 * controller, so all errors - menu, orders, payments - return the same JSON:
 * { "status": ..., "error": "...", "message": "..." }.
 * Originally MenuErrorHandler by member A, made global when the order module
 * arrived (session 3).
 */
@RestControllerAdvice
public class ApiErrorHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> businessError(BusinessException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(new ApiError(ex.getStatus(), ex.getError(), ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> invalidData() {
        return ResponseEntity.badRequest()
                .body(new ApiError(400, "INVALID_DATA", "Check the request data"));
    }
}
