package com.example.day13.student.dto;

import java.util.List;

public record StudentResponse(
        Long id,
        String name,
        String email,
        String department,
        Integer age,
        Integer marks,
        List<String> skills
) {
}
