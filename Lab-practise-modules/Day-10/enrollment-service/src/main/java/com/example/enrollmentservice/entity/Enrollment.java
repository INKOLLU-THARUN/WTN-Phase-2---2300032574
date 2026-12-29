package com.example.enrollmentservice.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
@Entity @Table(name = "enrollments")
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotNull @Column(nullable = false) private Long studentId;
    @NotNull @Column(nullable = false) private Long courseId;
    @NotNull @Column(nullable = false) private LocalDate enrollmentDate;
    @NotBlank @Column(nullable = false) private String status;
    public Enrollment() {}
    public Enrollment(Long id, Long studentId, Long courseId, LocalDate enrollmentDate, String status) {
        this.id = id; this.studentId = studentId; this.courseId = courseId; this.enrollmentDate = enrollmentDate; this.status = status;
    }
    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Long getCourseId() { return courseId; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public String getStatus() { return status; }
    public void setStudentId(Long v) { this.studentId = v; }
    public void setCourseId(Long v) { this.courseId = v; }
    public void setEnrollmentDate(LocalDate v) { this.enrollmentDate = v; }
    public void setStatus(String v) { this.status = v; }
}
