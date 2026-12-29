package com.example.day13.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseDescriptionRequest(
        @NotBlank @Size(max = 150) String courseName,
        @Size(max = 100) String category,
        @Size(max = 200) String audience,
        @Positive Integer durationHours,
        @Size(max = 50) String difficultyLevel
) {}
