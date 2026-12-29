package com.example.enrollmentservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.enrollmentservice.client.*;
import com.example.enrollmentservice.entity.Enrollment;
import com.example.enrollmentservice.exception.*;
import com.example.enrollmentservice.repository.EnrollmentRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {
    @Mock private EnrollmentRepository repo;
    @Mock private StudentDiscoveryClient studentClient;
    @Mock private CourseDiscoveryClient courseClient;
    @InjectMocks private EnrollmentService service;

    @Test
    void createEnrollment_discoversAndSaves() {
        Enrollment e = new Enrollment(null, 1L, 2L, LocalDate.now(), "ENROLLED");
        when(repo.save(any())).thenReturn(new Enrollment(5L, 1L, 2L, e.getEnrollmentDate(), "ENROLLED"));
        assertEquals(5L, service.create(e).getId());
        verify(studentClient).validateStudentExists(1L);
        verify(courseClient).validateCourseExists(2L);
    }

    @Test
    void createEnrollment_studentServiceDown_throws503Equivalent() {
        Enrollment e = new Enrollment(null, 1L, 2L, LocalDate.now(), "ENROLLED");
        doThrow(new ServiceUnavailableException("STUDENT-SERVICE unavailable via Eureka"))
                .when(studentClient).validateStudentExists(1L);
        assertThrows(ServiceUnavailableException.class, () -> service.create(e));
        verify(repo, never()).save(any());
    }
}
