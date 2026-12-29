package com.example.day12.course.dto;
import jakarta.validation.constraints.*;
public record CourseRequest(@NotBlank @Size(min=2,max=150) String courseName,@Size(max=1000) String description,@NotNull @Min(1) Integer duration,@NotBlank String instructor) {}
