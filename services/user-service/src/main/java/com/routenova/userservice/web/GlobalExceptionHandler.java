package com.routenova.userservice.web;

import com.routenova.common.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegal(IllegalArgumentException ex, HttpServletRequest req) {
        String msg = ex.getMessage() == null ? "INTERNAL_ERROR" : ex.getMessage();
        String code = msg.contains(":") ? msg.split(":")[0].trim() : "VALIDATION_ERROR";
        HttpStatus status = switch (code) {
            case "AUTH_INVALID_CREDENTIALS", "AUTH_TOKEN_EXPIRED" -> HttpStatus.UNAUTHORIZED;
            case "AUTH_FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "RESOURCE_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "DUPLICATE_RESOURCE" -> HttpStatus.CONFLICT;
            case "OTP_EXPIRED", "OTP_INVALID" -> HttpStatus.UNPROCESSABLE_ENTITY;
            default -> HttpStatus.BAD_REQUEST;
        };
        String message = msg.contains(":") ? msg.substring(msg.indexOf(':') + 1).trim() : msg;
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(), status.value(), status.getReasonPhrase(), code, message,
                req.getRequestURI(), req.getHeader("X-Correlation-Id")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " " + e.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b).orElse("validation failed");
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(), status.value(), status.getReasonPhrase(), "VALIDATION_ERROR", message,
                req.getRequestURI(), req.getHeader("X-Correlation-Id")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest req) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(), status.value(), status.getReasonPhrase(), "INTERNAL_ERROR", "unexpected error",
                req.getRequestURI(), req.getHeader("X-Correlation-Id")));
    }
}