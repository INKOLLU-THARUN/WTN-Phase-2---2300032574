package com.example.marks;
public class MarksNotFoundException extends RuntimeException {
 public MarksNotFoundException(Long id){super("Marks record not found: "+id);}
}
