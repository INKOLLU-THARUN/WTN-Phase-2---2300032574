package com.example.course;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="courses")
public class Course {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Column(unique=true,nullable=false) private String courseCode;
 @NotBlank @Column(nullable=false) private String courseName;
 private String description;
 @NotBlank private String department;
 @Positive private int credits;
 @Positive private int duration;
 @NotBlank private String instructor;
 private boolean active=true;
 public Course(){}
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getCourseCode(){return courseCode;} public void setCourseCode(String v){courseCode=v;}
 public String getCourseName(){return courseName;} public void setCourseName(String v){courseName=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
 public int getCredits(){return credits;} public void setCredits(int v){credits=v;}
 public int getDuration(){return duration;} public void setDuration(int v){duration=v;}
 public String getInstructor(){return instructor;} public void setInstructor(String v){instructor=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
