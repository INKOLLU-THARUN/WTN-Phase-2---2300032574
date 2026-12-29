package com.example.day12.enrollment.dto;
import jakarta.validation.constraints.NotNull;
public record EnrollmentRequest(@NotNull Long studentId,@NotNull Long courseId) {}
