package com.example.courseservice.exception;

public class DuplicateCourseException extends RuntimeException {
    public DuplicateCourseException(String code) {
        super("Course already exists with code: " + code);
    }
}
