package com.example.day12.enrollment.event;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class EnrollmentEventProducerTest {
    @Test void eventContainsRequiredKafkaPayload(){
        var event=new EnrollmentCreatedEvent(UUID.randomUUID(),101L,1L,"Asha",5L,"Java",Instant.now(),Instant.now());
        assertEquals(101L,event.enrollmentId());
        assertEquals(1L,event.studentId());
        assertEquals(5L,event.courseId());
        assertNotNull(event.eventId());
    }
}
