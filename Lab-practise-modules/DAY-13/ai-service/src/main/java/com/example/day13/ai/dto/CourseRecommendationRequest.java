package com.example.day13.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CourseRecommendationRequest(
        @Positive Long studentId,
        @NotEmpty List<@NotBlank String> interests,
        @NotBlank String goal,
        List<String> availableCourses
) {}
