package com.example.day12.enrollment.event;
import org.slf4j.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
@Component
public class EnrollmentEventProducer {
    private static final Logger log=LoggerFactory.getLogger(EnrollmentEventProducer.class);
    private final KafkaTemplate<String,EnrollmentCreatedEvent> kafkaTemplate;
    public EnrollmentEventProducer(KafkaTemplate<String,EnrollmentCreatedEvent> kafkaTemplate){this.kafkaTemplate=kafkaTemplate;}
    public void publish(EnrollmentCreatedEvent event){
        kafkaTemplate.send("enrollment-created",event.enrollmentId().toString(),event)
            .whenComplete((result,ex)->{
                if(ex!=null) log.error("Failed to publish enrollment eventId={}: {}",event.eventId(),ex.getMessage());
                else log.info("Published enrollment eventId={} to topic enrollment-created partition={} offset={}",
                    event.eventId(),result.getRecordMetadata().partition(),result.getRecordMetadata().offset());
            });
    }
}
