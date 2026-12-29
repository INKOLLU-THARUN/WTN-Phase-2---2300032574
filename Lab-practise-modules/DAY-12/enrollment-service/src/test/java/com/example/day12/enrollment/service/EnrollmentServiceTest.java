package com.example.day12.enrollment.service;
import com.example.day12.enrollment.dto.EnrollmentRequest;
import com.example.day12.enrollment.entity.Enrollment;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
class EnrollmentServiceTest {
    @Test void enrollmentRequestContainsIdentifiers(){
        var request=new EnrollmentRequest(1L,5L);
        assertEquals(1L,request.studentId());
        assertEquals(5L,request.courseId());
    }
    @Test void enrollmentEntityStartsCreated(){
        var enrollment=new Enrollment(1L,5L,Instant.now(),"CREATED");
        enrollment.setId(101L);
        assertEquals(101L,enrollment.getId());
        assertEquals("CREATED",enrollment.getStatus());
    }
}
