package com.example.courseservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Course name is required")
    @Size(min = 2, max = 120, message = "Course name must be between 2 and 120 characters")
    @Column(nullable = false)
    private String courseName;

    @NotBlank(message = "Course code is required")
    @Size(min = 2, max = 30, message = "Course code must be between 2 and 30 characters")
    @Column(nullable = false, unique = true)
    private String courseCode;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 week")
    @Column(nullable = false)
    private Integer duration;

    @NotNull(message = "Fees are required")
    @PositiveOrZero(message = "Fees must be zero or positive")
    @Column(nullable = false)
    private Double fees;

    public Course() {}

    public Course(Long id, String courseName, String courseCode, Integer duration, Double fees) {
        this.id = id;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.duration = duration;
        this.fees = fees;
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
