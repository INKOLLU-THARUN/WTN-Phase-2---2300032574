package com.example.studentservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(min = 2, max = 100)
    @Column(nullable = false)
    private String studentName;

    @NotBlank @Email
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank @Size(min = 2, max = 50)
    @Column(nullable = false)
    private String department;

    @NotNull @DecimalMin("0.0") @DecimalMax("100.0")
    @Column(nullable = false)
    private Double marks;

    public Student() {}
    public Student(Long id, String studentName, String email, String department, Double marks) {
        this.id = id; this.studentName = studentName; this.email = email; this.department = department; this.marks = marks;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
}
