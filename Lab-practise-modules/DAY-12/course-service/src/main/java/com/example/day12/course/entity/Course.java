package com.example.day12.course.entity;
import jakarta.persistence.*;
@Entity
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String courseName;
    @Column(length=1000) private String description;
    private Integer duration;
    private String instructor;
    public Course() {}
    public Course(String courseName,String description,Integer duration,String instructor){this.courseName=courseName;this.description=description;this.duration=duration;this.instructor=instructor;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCourseName(){return courseName;} public void setCourseName(String courseName){this.courseName=courseName;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public Integer getDuration(){return duration;} public void setDuration(Integer duration){this.duration=duration;}
    public String getInstructor(){return instructor;} public void setInstructor(String instructor){this.instructor=instructor;}
}
