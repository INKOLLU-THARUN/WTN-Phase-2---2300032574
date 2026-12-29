package com.example.day13.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record StudentSummaryRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 100) String department,
        @Min(0) @Max(100) Integer marks,
        @NotEmpty @Size(max = 30) List<@NotBlank @Size(max = 50) String> skills
) {}
