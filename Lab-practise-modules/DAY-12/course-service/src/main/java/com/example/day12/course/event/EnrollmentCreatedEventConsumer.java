package com.example.day12.course.event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class EnrollmentCreatedEventConsumer {
    private static final Logger log=LoggerFactory.getLogger(EnrollmentCreatedEventConsumer.class);
    private final Set<String> processedEventIds=ConcurrentHashMap.newKeySet();
    @KafkaListener(topics="enrollment-created",groupId="course-service-group")
    public void consume(EnrollmentCreatedEvent event){
        log.info("Received EnrollmentCreatedEvent: eventId={}, enrollmentId={}, studentId={}, studentName={}, courseId={}, courseName={}, eventTimestamp={}",
            event.eventId(),event.enrollmentId(),event.studentId(),event.studentName(),event.courseId(),event.courseName(),event.eventTimestamp());
        if(event.eventId()!=null && !processedEventIds.add(event.eventId().toString())){
            log.info("Duplicate enrollment event ignored: eventId={}",event.eventId());
            return;
        }
        if(event.enrollmentId()==null||event.studentId()==null||event.courseId()==null){
            throw new IllegalArgumentException("Invalid enrollment event: missing required identifier");
        }
        log.info("Enrollment event processed successfully: eventId={}, enrollmentId={}, status=SUCCESS",event.eventId(),event.enrollmentId());
    }
}
