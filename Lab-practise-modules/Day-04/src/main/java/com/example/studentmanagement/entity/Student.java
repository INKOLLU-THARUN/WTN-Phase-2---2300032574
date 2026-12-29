package com.example.studentmanagement.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="students")
public class Student {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long studentId;
 @NotBlank(message="Student name cannot be empty") @Column(nullable=false) private String studentName;
 @NotBlank(message="Department cannot be empty") @Column(nullable=false) private String department;
 @NotBlank(message="Email cannot be empty") @Email(message="Email must be a valid email address") @Column(nullable=false, unique=true) private String email;
 @NotNull(message="Marks are required") @Min(value=0,message="Marks must be between 0 and 100") @Max(value=100,message="Marks must be between 0 and 100") private Integer marks;
 public Student() {}
 public Student(String studentName,String department,String email,Integer marks) { this.studentName=studentName; this.department=department; this.email=email; this.marks=marks; }
 public Long getStudentId(){return studentId;} public void setStudentId(Long v){studentId=v;}
 public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
 public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public Integer getMarks(){return marks;} public void setMarks(Integer v){marks=v;}
}
