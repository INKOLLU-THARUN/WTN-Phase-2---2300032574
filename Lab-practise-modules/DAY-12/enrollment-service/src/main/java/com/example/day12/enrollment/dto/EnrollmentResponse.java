package com.example.day12.enrollment.dto;
import java.time.Instant;
public record EnrollmentResponse(Long id,Long studentId,Long courseId,Instant enrollmentDate,String status) {}
