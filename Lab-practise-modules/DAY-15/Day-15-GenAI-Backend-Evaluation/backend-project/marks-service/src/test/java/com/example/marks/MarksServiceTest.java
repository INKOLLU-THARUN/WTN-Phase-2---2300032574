package com.example.marks;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class MarksServiceTest {
 @Mock MarksRepository repository; @Mock StudentClient studentClient; @Mock CourseClient courseClient;
 @InjectMocks MarksService service;
 @Test void calculateMarksGradeAndPercentage(){
  Marks m=valid();when(studentClient.getStudent(1L)).thenReturn(new Object());when(courseClient.getCourse(1L)).thenReturn(new Object());when(repository.save(m)).thenReturn(m);
  Marks saved=service.create(m);assertEquals(80.0,saved.getTotalMarks());assertEquals(80.0,saved.getPercentage());assertEquals("A",saved.getGrade());
 }
 @Test void rejectNegativeMarks(){Marks m=valid();m.setInternalMarks(-1);assertThrows(IllegalArgumentException.class,()->service.create(m));verify(repository,never()).save(any());}
 @Test void rejectMarksAboveMaximum(){Marks m=valid();m.setExternalMarks(60);assertThrows(IllegalArgumentException.class,()->service.create(m));}
 @Test void missingMarksRecord(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(MarksNotFoundException.class,()->service.get(99L));}
 private Marks valid(){Marks m=new Marks();m.setStudentId(1L);m.setCourseId(1L);m.setSubjectName("Data Structures");m.setInternalMarks(30);m.setExternalMarks(50);m.setMaximumMarks(100);m.setSemester(1);m.setAcademicYear("2025-26");return m;}
}
