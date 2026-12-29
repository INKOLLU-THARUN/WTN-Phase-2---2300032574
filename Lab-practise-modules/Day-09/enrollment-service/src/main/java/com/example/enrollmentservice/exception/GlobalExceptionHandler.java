package com.example.enrollmentservice.exception;

import com.example.enrollmentservice.dto.ApiError;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EnrollmentNotFoundException.class)
    public ResponseEntity<ApiError> notFound(EnrollmentNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, "Not Found", ex.getMessage(), LocalDateTime.now(), List.of()));
    }
    @ExceptionHandler(InvalidReferenceException.class)
    public ResponseEntity<ApiError> badRef(InvalidReferenceException ex) {
        return ResponseEntity.badRequest().body(new ApiError(400, "Invalid Reference", ex.getMessage(), LocalDateTime.now(), List.of()));
    }
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ApiError> unavail(ServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ApiError(503, "Service Unavailable", ex.getMessage(), LocalDateTime.now(), List.of()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> val(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getDefaultMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400, "Validation Failed", "Request validation failed", LocalDateTime.now(), details));
    }
}
