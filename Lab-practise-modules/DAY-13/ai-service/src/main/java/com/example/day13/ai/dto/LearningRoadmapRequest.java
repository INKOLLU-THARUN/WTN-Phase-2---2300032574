package com.example.day13.ai.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LearningRoadmapRequest(
        @NotBlank @Size(max = 200) String goal,
        @Size(max = 100) String currentLevel,
        @Min(1) Integer weeks
) {}
