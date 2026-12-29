package com.example.courseservice.exception;

import com.example.courseservice.dto.ApiError;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(CourseNotFoundException.class)
    public ResponseEntity<ApiError> notFound(CourseNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, "Not Found", ex.getMessage(), LocalDateTime.now(), List.of()));
    }
    @ExceptionHandler(DuplicateCourseException.class)
    public ResponseEntity<ApiError> dup(DuplicateCourseException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(409, "Conflict", ex.getMessage(), LocalDateTime.now(), List.of()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> badReq(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getDefaultMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400, "Validation Failed", "Request validation failed", LocalDateTime.now(), details));
    }
}
