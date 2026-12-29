package com.example.student;
import java.time.LocalDate;
public record StudentResponse(Long id,String studentId,String firstName,String lastName,String name,String email,String phoneNumber,String department,String address,LocalDate dateOfBirth) {}
