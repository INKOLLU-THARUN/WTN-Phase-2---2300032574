package com.example.marks;
import java.util.List;
public record ResultSummary(Long studentId,int subjectCount,double averagePercentage,double totalMarks, String overallGrade,List<Marks> marks){}
