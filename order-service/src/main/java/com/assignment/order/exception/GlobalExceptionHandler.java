package com.assignment.order.exception;

import com.assignment.order.exception.InsufficientStockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<String> handleInsufficientStock(InsufficientStockException ex) {
        // Maps InsufficientStockException (Business Error) to 400 BAD REQUEST
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleServiceUnavailable(RuntimeException ex) {
        // Maps general RuntimeException (Technical Error, including Circuit Open fallback) to 503 SERVICE UNAVAILABLE
        // You might check if ex.getMessage() contains "Circuit" for more specific mapping
        return new ResponseEntity<>("Service unavailable. Please try again later.", HttpStatus.SERVICE_UNAVAILABLE);
    }
}