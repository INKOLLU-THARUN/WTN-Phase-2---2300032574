package com.example.day12.enrollment.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long studentId;
    @Column(nullable=false) private Long courseId;
    @Column(nullable=false) private Instant enrollmentDate;
    @Column(nullable=false) private String status;
    public Enrollment(){}
    public Enrollment(Long studentId,Long courseId,Instant enrollmentDate,String status){this.studentId=studentId;this.courseId=courseId;this.enrollmentDate=enrollmentDate;this.status=status;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getStudentId(){return studentId;} public void setStudentId(Long studentId){this.studentId=studentId;}
    public Long getCourseId(){return courseId;} public void setCourseId(Long courseId){this.courseId=courseId;}
    public Instant getEnrollmentDate(){return enrollmentDate;} public void setEnrollmentDate(Instant enrollmentDate){this.enrollmentDate=enrollmentDate;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
