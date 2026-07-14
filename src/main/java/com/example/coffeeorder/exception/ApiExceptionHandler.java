package com.example.coffeeorder.exception;

import com.example.coffeeorder.dto.error.ApiErrorResponse;
import com.example.coffeeorder.dto.error.FieldViolationResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", exception.getMessage(), request, List.of());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    ResponseEntity<ApiErrorResponse> handleInsufficientBalance(InsufficientBalanceException exception,
                                                                HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "INSUFFICIENT_BALANCE", exception.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception,
                                                       HttpServletRequest request) {
        List<FieldViolationResponse> violations = exception.getBindingResult().getFieldErrors().stream()
            .map(this::toViolation)
            .toList();
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Request validation failed", request, violations);
    }

    private FieldViolationResponse toViolation(FieldError error) {
        return new FieldViolationResponse(error.getField(), error.getDefaultMessage());
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String code, String message,
                                                   HttpServletRequest request,
                                                   List<FieldViolationResponse> violations) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(
            Instant.now(), status.value(), code, message, request.getRequestURI(), violations));
    }
}
