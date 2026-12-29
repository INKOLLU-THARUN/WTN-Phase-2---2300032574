package com.example.day12.course.service;
import com.example.day12.course.dto.CourseRequest;
import com.example.day12.course.entity.Course;
import com.example.day12.course.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock CourseRepository repository;
    @InjectMocks CourseService service;
    @Test void crudOperations(){
        Course c=new Course("Java","Spring course",40,"Dr Rao"); c.setId(5L);
        when(repository.save(any(Course.class))).thenReturn(c);
        assertEquals(5L,service.create(new CourseRequest("Java","Spring course",40,"Dr Rao")).id());
        when(repository.findById(5L)).thenReturn(Optional.of(c));
        assertEquals("Java",service.findById(5L).courseName());
        when(repository.existsById(5L)).thenReturn(true);
        service.delete(5L);
        verify(repository).deleteById(5L);
    }
}
