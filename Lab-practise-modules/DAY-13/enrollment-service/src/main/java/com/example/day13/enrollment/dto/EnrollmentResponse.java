package com.example.day13.enrollment.dto;

import java.time.Instant;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long courseId,
        Instant enrollmentDate,
        String status
) {
}
