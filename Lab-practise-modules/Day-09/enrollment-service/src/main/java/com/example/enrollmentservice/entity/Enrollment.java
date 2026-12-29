package com.example.enrollmentservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "enrollments")
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @Column(nullable = false)
    private Long studentId;
    @NotNull @Column(nullable = false)
    private Long courseId;
    @NotNull @Column(nullable = false)
    private LocalDate enrollmentDate;
    @NotBlank @Column(nullable = false)
    private String status;

    public Enrollment() {}
    public Enrollment(Long id, Long studentId, Long courseId, LocalDate enrollmentDate, String status) {
        this.id = id; this.studentId = studentId; this.courseId = courseId; this.enrollmentDate = enrollmentDate; this.status = status;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
