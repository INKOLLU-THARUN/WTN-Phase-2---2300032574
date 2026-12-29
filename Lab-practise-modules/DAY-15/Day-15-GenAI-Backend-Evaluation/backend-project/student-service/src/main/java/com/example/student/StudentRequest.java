package com.example.student;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record StudentRequest(
        String studentId,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phoneNumber,
        @NotBlank String department,
        String address,
        LocalDate dateOfBirth
) {
    public String name(){return firstName+" "+lastName;}
}
