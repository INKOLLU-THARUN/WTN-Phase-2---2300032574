package com.example.studentservice.exception;

import com.example.studentservice.dto.ApiError;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ApiError> nf(StudentNotFoundException ex) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, "Not Found", ex.getMessage(), LocalDateTime.now(), List.of())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> val(MethodArgumentNotValidException ex) {
        List<String> d = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getDefaultMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400, "Validation Failed", "Invalid payload", LocalDateTime.now(), d));
    }
}
