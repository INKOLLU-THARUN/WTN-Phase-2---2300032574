package com.example.day14.ai.evaluation;
import java.time.Instant;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException ex) {
    return ResponseEntity.badRequest().body(error("INVALID_REQUEST","Request validation failed"));
  }
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String,Object>> invalid(IllegalArgumentException ex) {
    return ResponseEntity.badRequest().body(error("INVALID_REQUEST",ex.getMessage()));
  }
  @ExceptionHandler(NoSuchElementException.class)
  public ResponseEntity<Map<String,Object>> missing(NoSuchElementException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("NOT_FOUND",ex.getMessage()));
  }
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String,Object>> unexpected(Exception ex) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
      .body(error("INTERNAL_ERROR","Unexpected AI evaluation error"));
  }
  private Map<String,Object> error(String code,String message) {
    return Map.of("timestamp",Instant.now().toString(),"code",code,"message",message);
  }
}
