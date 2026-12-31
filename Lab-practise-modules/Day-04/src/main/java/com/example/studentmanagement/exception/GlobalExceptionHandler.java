package com.example.studentmanagement.exception;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
 @ExceptionHandler(StudentNotFoundException.class) public ResponseEntity<ApiError> notFound(StudentNotFoundException e,HttpServletRequest r){return build(HttpStatus.NOT_FOUND,e.getMessage(),r,null);}
 @ExceptionHandler(DuplicateStudentException.class) public ResponseEntity<ApiError> duplicate(DuplicateStudentException e,HttpServletRequest r){return build(HttpStatus.CONFLICT,e.getMessage(),r,null);}
 @ExceptionHandler(InvalidMarksException.class) public ResponseEntity<ApiError> invalidMarks(InvalidMarksException e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,e.getMessage(),r,null);}
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ResponseEntity<ApiError> unreadableRequest(HttpMessageNotReadableException e,HttpServletRequest r){return build(HttpStatus.BAD_REQUEST,"Request body is missing or malformed",r,null);}
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e,HttpServletRequest r){
  Map<String,String> errors=new LinkedHashMap<>();
  for(FieldError f:e.getBindingResult().getFieldErrors()) errors.putIfAbsent(f.getField(),f.getDefaultMessage());
  return build(HttpStatus.BAD_REQUEST,"Request validation failed",r,errors);
 }
 @ExceptionHandler(Exception.class) public ResponseEntity<ApiError> other(Exception e,HttpServletRequest r){logger.error("Unhandled request error for {}",r.getRequestURI(),e);return build(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred",r,null);}
 private ResponseEntity<ApiError> build(HttpStatus s,String msg,HttpServletRequest r,Map<String,String> errors){
  return ResponseEntity.status(s).body(new ApiError(LocalDateTime.now(),s.value(),s.getReasonPhrase(),msg,r.getRequestURI(),errors));
 }
}
