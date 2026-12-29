package com.example.course;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
 @Mock CourseRepository repository;
 @InjectMocks CourseService service;
 @Test void createAndRetrieveCourse(){
  Course c=new Course();c.setCourseCode("CSE101");c.setCourseName("Data Structures");c.setDepartment("CSE");c.setCredits(4);c.setDuration(16);c.setInstructor("Instructor");
  when(repository.save(c)).thenReturn(c); assertSame(c,service.create(c));
  c.setId(1L);when(repository.findById(1L)).thenReturn(Optional.of(c));assertSame(c,service.get(1L));
 }
 @Test void missingCourseThrows(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(CourseNotFoundException.class,()->service.get(99L));}
 @Test void deleteExistingCourse(){when(repository.existsById(1L)).thenReturn(true);service.delete(1L);verify(repository).deleteById(1L);}
}
