package com.example.studentmanagement.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "students")
@Schema(name = "Student", description = "Represents a student record in the Student Management System")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique auto-generated identifier of the student", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Student name is required")
    @Size(min = 2, max = 100, message = "Student name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    @Schema(description = "Full name of the student", example = "Aarav Sharma", requiredMode = Schema.RequiredMode.REQUIRED)
    private String studentName;

    @NotBlank(message = "Department is required")
    @Size(min = 2, max = 50, message = "Department must be between 2 and 50 characters")
    @Column(nullable = false, length = 50)
    @Schema(description = "Academic department of the student", example = "Computer Science", requiredMode = Schema.RequiredMode.REQUIRED)
    private String department;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Column(nullable = false, unique = true, length = 254)
    @Schema(description = "Unique email address of the student", example = "aarav.sharma@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotNull(message = "Marks are required")
    @DecimalMin(value = "0.0", message = "Marks must be at least 0.0")
    @DecimalMax(value = "100.0", message = "Marks must not exceed 100.0")
    @Column(nullable = false)
    @Schema(description = "Marks obtained by the student (0.0 to 100.0)", example = "88.5", minimum = "0.0", maximum = "100.0", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double marks;

    public Student() {
    }

    public Student(Long id, String studentName, String department, String email, Double marks) {
        this.id = id;
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Double getMarks() {
        return marks;
    }

    public void setMarks(Double marks) {
        this.marks = marks;
    }
}
