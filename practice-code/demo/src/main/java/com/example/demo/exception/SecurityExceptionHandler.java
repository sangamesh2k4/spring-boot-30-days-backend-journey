package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class SecurityExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleSecurityException(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();

        // Check if this is our specific reuse error
        if (ex.getMessage().contains("reuse detected")) {
            error.put("error", "Security Breach Detected");
            error.put("message", "This token has already been used. All sessions revoked.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }

        error.put("error", "Internal Server Error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
