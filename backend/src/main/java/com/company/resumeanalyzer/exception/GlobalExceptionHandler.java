package com.company.resumeanalyzer.exception;

import com.company.resumeanalyzer.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiErrorResponse> notFound(RuntimeException ex, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }
    @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class, ConstraintViolationException.class,
            MaxUploadSizeExceededException.class})
    ResponseEntity<ApiErrorResponse> badRequest(Exception ex, HttpServletRequest request) {
        String message = ex instanceof MaxUploadSizeExceededException
                ? "Resume file must not exceed 5MB" : ex.getMessage();
        return response(HttpStatus.BAD_REQUEST, message, request, List.of());
    }
    @ExceptionHandler({UnauthorizedException.class, AccessDeniedException.class})
    ResponseEntity<ApiErrorResponse> unauthorized(Exception ex, HttpServletRequest request) {
        return response(HttpStatus.UNAUTHORIZED, ex instanceof UnauthorizedException ? ex.getMessage() : "Unauthorized", request, List.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage()).toList();
        return response(HttpStatus.BAD_REQUEST, "Validation failed", request, details);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> internal(Exception ex, HttpServletRequest request) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, List.of());
    }
    private ResponseEntity<ApiErrorResponse> response(HttpStatus status, String message,
                                                       HttpServletRequest request, List<String> details) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(Instant.now(), status.value(),
                status.getReasonPhrase(), message, request.getRequestURI(), MDC.get("correlationId"), details));
    }
}
