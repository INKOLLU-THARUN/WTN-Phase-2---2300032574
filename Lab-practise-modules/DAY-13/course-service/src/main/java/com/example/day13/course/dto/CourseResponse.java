package com.example.day13.course.dto;

public record CourseResponse(
        Long id,
        String courseName,
        String description,
        Integer duration,
        String instructor,
        String category,
        String difficultyLevel
) {
}
