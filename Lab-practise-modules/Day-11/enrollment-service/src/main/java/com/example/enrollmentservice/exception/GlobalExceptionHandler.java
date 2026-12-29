package com.example.enrollmentservice.exception;
import com.example.enrollmentservice.dto.ApiError;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeoutException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EnrollmentNotFoundException.class)
    public ResponseEntity<ApiError> nf(EnrollmentNotFoundException ex) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, "Not Found", ex.getMessage(), LocalDateTime.now(), List.of())); }
    @ExceptionHandler(InvalidReferenceException.class)
    public ResponseEntity<ApiError> ref(InvalidReferenceException ex) { return ResponseEntity.badRequest().body(new ApiError(400, "Invalid Reference", ex.getMessage(), LocalDateTime.now(), List.of())); }
    @ExceptionHandler({ServiceUnavailableException.class, CallNotPermittedException.class})
    public ResponseEntity<ApiError> un(Exception ex) { return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ApiError(503, "Service Unavailable", ex.getMessage(), LocalDateTime.now(), List.of())); }
    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<ApiError> rl(RequestNotPermitted ex) { return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiError(429, "Too Many Requests", "Rate limit exceeded for enrollment creation", LocalDateTime.now(), List.of())); }
    @ExceptionHandler(BulkheadFullException.class)
    public ResponseEntity<ApiError> bh(BulkheadFullException ex) { return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ApiError(503, "Bulkhead Full", "Concurrent enrollment limit reached", LocalDateTime.now(), List.of())); }
    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ApiError> to(TimeoutException ex) { return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(new ApiError(408, "Request Timeout", "Downstream operation timed out", LocalDateTime.now(), List.of())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> val(MethodArgumentNotValidException ex) {
        List<String> d = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getDefaultMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400, "Validation Failed", "Invalid payload", LocalDateTime.now(), d));
    }
}
