package com.example.day12.course.event;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
class EnrollmentCreatedEventConsumerTest {
    @Test void processesEventAndRejectsMissingIdentifiers(){
        var consumer=new EnrollmentCreatedEventConsumer();
        var event=new EnrollmentCreatedEvent(UUID.randomUUID(),101L,1L,"Asha",5L,"Java",Instant.now(),Instant.now());
        assertDoesNotThrow(()->consumer.consume(event));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
            ()->consumer.consume(new EnrollmentCreatedEvent(UUID.randomUUID(),null,1L,"Asha",5L,"Java",Instant.now(),Instant.now())));
    }
}
