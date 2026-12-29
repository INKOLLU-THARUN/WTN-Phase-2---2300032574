package com.example.day12.student.dto;
import jakarta.validation.constraints.*;
public record StudentRequest(
    @NotBlank @Size(min=2,max=100) String name,
    @NotBlank @Email String email,
    @NotBlank @Size(max=100) String department,
    @NotNull @Min(1) @Max(120) Integer age) {}
