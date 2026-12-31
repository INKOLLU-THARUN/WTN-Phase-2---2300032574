package com.example.marksservice.exception;

public class MarksNotFoundException extends RuntimeException {
    public MarksNotFoundException(Long id) {
        super("Marks record not found with id: " + id);
    }
}
