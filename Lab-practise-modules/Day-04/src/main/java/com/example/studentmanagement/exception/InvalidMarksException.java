package com.example.studentmanagement.exception;
public class InvalidMarksException extends RuntimeException {
 public InvalidMarksException(Integer marks){super("Marks must be between 0 and 100. Received: "+marks);}
}
