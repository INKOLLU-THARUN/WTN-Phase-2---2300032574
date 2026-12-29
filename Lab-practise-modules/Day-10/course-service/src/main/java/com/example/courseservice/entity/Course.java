package com.example.courseservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(min = 2, max = 120) @Column(nullable = false) private String courseName;
    @NotBlank @Size(min = 2, max = 30) @Column(nullable = false, unique = true) private String courseCode;
    @NotNull @Min(1) @Column(nullable = false) private Integer duration;
    @NotNull @PositiveOrZero @Column(nullable = false) private Double fees;
    public Course() {}
    public Course(Long id, String courseName, String courseCode, Integer duration, Double fees) {
        this.id = id; this.courseName = courseName; this.courseCode = courseCode; this.duration = duration; this.fees = fees;
    }
    public Long getId() { return id; }
    public String getCourseName() { return courseName; }
    public String getCourseCode() { return courseCode; }
    public Integer getDuration() { return duration; }
    public Double getFees() { return fees; }
    public void setCourseName(String v) { this.courseName = v; }
    public void setCourseCode(String v) { this.courseCode = v; }
    public void setDuration(Integer v) { this.duration = v; }
    public void setFees(Double v) { this.fees = v; }
}
