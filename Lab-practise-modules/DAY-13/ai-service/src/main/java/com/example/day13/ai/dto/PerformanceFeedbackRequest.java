package com.example.day13.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerformanceFeedbackRequest(
        @NotBlank @Size(max = 100) String studentName,
        @Min(0) @Max(100) Integer marks,
        @Min(0) @Max(100) Integer attendance,
        @Size(max = 500) String subjectNotes
) {}
