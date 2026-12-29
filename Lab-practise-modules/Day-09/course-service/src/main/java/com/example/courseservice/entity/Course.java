package com.example.courseservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(min = 2, max = 120) @Column(nullable = false)
    private String courseName;
    @NotBlank @Size(min = 2, max = 30) @Column(nullable = false, unique = true)
    private String courseCode;
    @NotNull @Min(1) @Column(nullable = false)
    private Integer duration;
    @NotNull @PositiveOrZero @Column(nullable = false)
    private Double fees;

    public Course() {}
    public Course(Long id, String courseName, String courseCode, Integer duration, Double fees) {
        this.id = id; this.courseName = courseName; this.courseCode = courseCode; this.duration = duration; this.fees = fees;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public Double getFees() { return fees; }
    public void setFees(Double fees) { this.fees = fees; }
}
