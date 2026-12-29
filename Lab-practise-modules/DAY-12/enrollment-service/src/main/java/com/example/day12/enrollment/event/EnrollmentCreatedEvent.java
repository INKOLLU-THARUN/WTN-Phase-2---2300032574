package com.example.day12.enrollment.event;
import java.time.Instant;
import java.util.UUID;
public record EnrollmentCreatedEvent(UUID eventId,Long enrollmentId,Long studentId,String studentName,Long courseId,String courseName,Instant enrollmentDate,Instant eventTimestamp) {}
