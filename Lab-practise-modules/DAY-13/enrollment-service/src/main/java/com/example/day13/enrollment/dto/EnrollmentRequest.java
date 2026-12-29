package com.example.day13.enrollment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record EnrollmentRequest(
        @NotNull @Positive Long studentId,
        @NotNull @Positive Long courseId,
        Instant enrollmentDate,
        @Pattern(regexp = "ENROLLED|COMPLETED|DROPPED", message = "must be ENROLLED, COMPLETED, or DROPPED") String status
) {
}
