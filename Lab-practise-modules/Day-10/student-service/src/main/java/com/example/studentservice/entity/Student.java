package com.example.studentservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity @Table(name = "students")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(min = 2, max = 100) @Column(nullable = false) private String studentName;
    @NotBlank @Email @Column(nullable = false, unique = true) private String email;
    @NotBlank @Size(min = 2, max = 50) @Column(nullable = false) private String department;
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") @Column(nullable = false) private Double marks;
    public Student() {}
    public Student(Long id, String studentName, String email, String department, Double marks) {
        this.id = id; this.studentName = studentName; this.email = email; this.department = department; this.marks = marks;
    }
    public Long getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Double getMarks() { return marks; }
    public void setStudentName(String v) { this.studentName = v; }
    public void setEmail(String v) { this.email = v; }
    public void setDepartment(String v) { this.department = v; }
    public void setMarks(Double v) { this.marks = v; }
}
