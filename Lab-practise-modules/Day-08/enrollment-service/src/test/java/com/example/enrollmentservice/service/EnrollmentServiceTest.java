package com.example.enrollmentservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.enrollmentservice.client.CourseClient;
import com.example.enrollmentservice.client.StudentClient;
import com.example.enrollmentservice.entity.Enrollment;
import com.example.enrollmentservice.exception.InvalidReferenceException;
import com.example.enrollmentservice.exception.ServiceUnavailableException;
import com.example.enrollmentservice.repository.EnrollmentRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentClient studentClient;

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void createEnrollment_validRefs_saves() {
        Enrollment e = new Enrollment(null, 1L, 2L, LocalDate.now(), "ENROLLED");
        when(enrollmentRepository.save(any())).thenReturn(new Enrollment(10L, 1L, 2L, e.getEnrollmentDate(), "ENROLLED"));

        Enrollment saved = enrollmentService.createEnrollment(e);
        assertEquals(10L, saved.getId());
        verify(studentClient).validateStudentExists(1L);
        verify(courseClient).validateCourseExists(2L);
    }

    @Test
    void createEnrollment_missingStudent_throwsWithoutSaving() {
        Enrollment e = new Enrollment(null, 99L, 2L, LocalDate.now(), "ENROLLED");
        doThrow(new InvalidReferenceException("Student not found")).when(studentClient).validateStudentExists(99L);

        assertThrows(InvalidReferenceException.class, () -> enrollmentService.createEnrollment(e));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void createEnrollment_courseServiceDown_throwsServiceUnavailable() {
        Enrollment e = new Enrollment(null, 1L, 2L, LocalDate.now(), "ENROLLED");
        doThrow(new ServiceUnavailableException("Course Service is currently unavailable"))
                .when(courseClient).validateCourseExists(2L);

        assertThrows(ServiceUnavailableException.class, () -> enrollmentService.createEnrollment(e));
        verify(enrollmentRepository, never()).save(any());
    }
}
