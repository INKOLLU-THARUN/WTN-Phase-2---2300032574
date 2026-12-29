package com.example.day13.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record StudentRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 100) String department,
        @NotNull @Min(16) @Max(80) Integer age,
        @NotNull @Min(0) @Max(100) Integer marks,
        @NotNull @Size(max = 30) List<@NotBlank @Size(max = 50) String> skills
) {
}
