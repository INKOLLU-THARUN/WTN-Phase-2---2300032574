package com.example.courseservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.courseservice.entity.Course;
import com.example.courseservice.exception.CourseNotFoundException;
import com.example.courseservice.repository.CourseRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void getAllCourses_returnsList() {
        when(courseRepository.findAll()).thenReturn(List.of(
                new Course(1L, "Spring Boot", "CS301", "Backend development", 8, "Computer Science")
        ));
        assertEquals(1, courseService.getAllCourses().size());
        verify(courseRepository).findAll();
    }

    @Test
    void getCourseById_missingThrowsNotFound() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CourseNotFoundException.class, () -> courseService.getCourseById(99L));
    }
}
