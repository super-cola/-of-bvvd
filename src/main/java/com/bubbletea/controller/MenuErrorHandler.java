package com.bubbletea.controller;

import com.bubbletea.dto.ErrorResponse;
import com.bubbletea.error.BadRequestException;
import com.bubbletea.error.NotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {DrinkController.class, ToppingController.class, CustomerController.class})
public class MenuErrorHandler {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> missing(NotFoundException ex) {
        return ResponseEntity.status(404).body(new ErrorResponse(404, ex.getError(), ex.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> badRequest(BadRequestException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(400, ex.getError(), ex.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> invalidData() {
        return ResponseEntity.badRequest().body(new ErrorResponse(400, "INVALID_DATA", "Check the request data"));
    }
}
