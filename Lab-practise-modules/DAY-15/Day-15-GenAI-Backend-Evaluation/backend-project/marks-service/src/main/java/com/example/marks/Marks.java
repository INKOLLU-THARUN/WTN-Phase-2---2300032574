package com.example.marks;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="marks")
public class Marks {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Positive private Long studentId;
 @Positive private Long courseId;
 @NotBlank private String subjectName;
 @DecimalMin("0.0") private double internalMarks;
 @DecimalMin("0.0") private double externalMarks;
 private double totalMarks;
 @DecimalMin("0.1") private double maximumMarks;
 private double percentage;
 private String grade;
 @Positive private int semester;
 @NotBlank private String academicYear;
 public Marks(){}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getStudentId(){return studentId;} public void setStudentId(Long v){studentId=v;}
 public Long getCourseId(){return courseId;} public void setCourseId(Long v){courseId=v;}
 public String getSubjectName(){return subjectName;} public void setSubjectName(String v){subjectName=v;}
 public double getInternalMarks(){return internalMarks;} public void setInternalMarks(double v){internalMarks=v;}
 public double getExternalMarks(){return externalMarks;} public void setExternalMarks(double v){externalMarks=v;}
 public double getTotalMarks(){return totalMarks;} public void setTotalMarks(double v){totalMarks=v;}
 public double getMaximumMarks(){return maximumMarks;} public void setMaximumMarks(double v){maximumMarks=v;}
 public double getPercentage(){return percentage;} public void setPercentage(double v){percentage=v;}
 public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
 public int getSemester(){return semester;} public void setSemester(int v){semester=v;}
 public String getAcademicYear(){return academicYear;} public void setAcademicYear(String v){academicYear=v;}
}
