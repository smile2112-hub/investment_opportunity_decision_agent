package com.smartinvest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/** Converts invalid API input into clear field-level errors. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Maps validation failures to HTTP 400 with a readable message. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 400);
        body.put("error", "Invalid investor profile");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
