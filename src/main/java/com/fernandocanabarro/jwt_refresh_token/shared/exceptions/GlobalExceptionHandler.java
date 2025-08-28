package com.fernandocanabarro.jwt_refresh_token.shared.exceptions;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.fernandocanabarro.jwt_refresh_token.shared.dto.StandardError;
import com.fernandocanabarro.jwt_refresh_token.shared.dto.ValidationError;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<StandardError> badRequestException(BadRequestException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String error = "Bad Request";
        return ResponseEntity.status(status).body(this.generateStandardError(status, error, ex.getMessage(), request));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<StandardError> unauthorizedException(UnauthorizedException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        String error = "Unauthorized";
        return ResponseEntity.status(status).body(this.generateStandardError(status, error, ex.getMessage(), request));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<StandardError> forbiddenException(ForbiddenException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        String error = "Forbidden";
        return ResponseEntity.status(status).body(this.generateStandardError(status, error, ex.getMessage(), request));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<StandardError> notFoundException(NotFoundException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        String error = "Not Found";
        return ResponseEntity.status(status).body(this.generateStandardError(status, error, ex.getMessage(), request));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<StandardError> conflictException(ConflictException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.CONFLICT;
        String error = "Conflict";
        return ResponseEntity.status(status).body(this.generateStandardError(status, error, ex.getMessage(), request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> unprocessableEntityException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
        String error = "Unprocessable Entity";
        ValidationError validationError = new ValidationError(Instant.now(), status.value(), error, "Validation failed", request.getRequestURI());
        ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
            validationError.addError(fieldError.getField(), fieldError.getDefaultMessage());
        });
        return ResponseEntity.status(status).body(validationError);
    }

    private StandardError generateStandardError(HttpStatus status, String error, String message, HttpServletRequest request) {
        return new StandardError(Instant.now(), status.value(), error, message, request.getRequestURI());
    }

}
