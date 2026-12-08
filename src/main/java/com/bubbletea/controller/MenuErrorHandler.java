package com.bubbletea.controller;

import com.bubbletea.exception.ApiError;
import com.bubbletea.exception.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {DrinkController.class, ToppingController.class, CustomerController.class})
public class MenuErrorHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> businessError(BusinessException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(new ApiError(ex.getStatus(), ex.getError(), ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> invalidData() {
        return ResponseEntity.badRequest().body(new ApiError(400, "INVALID_DATA", "Check the request data"));
    }
}
