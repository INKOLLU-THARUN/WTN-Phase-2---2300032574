package com.example.day12.course.config;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.FixedBackOff;
@Configuration
public class KafkaConsumerConfig {
    private static final Logger log=LoggerFactory.getLogger(KafkaConsumerConfig.class);
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object,Object> kafkaTemplate){
        DeadLetterPublishingRecoverer recoverer=new DeadLetterPublishingRecoverer(kafkaTemplate,(record,ex)->{
            log.error("Publishing failed record to DLT topic enrollment-created-dlt. topic={}, partition={}, offset={}, key={}, error={}",
                record.topic(),record.partition(),record.offset(),record.key(),ex.getMessage());
            return new org.apache.kafka.common.TopicPartition("enrollment-created-dlt",record.partition());
        });
        DefaultErrorHandler handler=new DefaultErrorHandler(recoverer,new FixedBackOff(1000L,2));
        handler.addNotRetryableExceptions(org.springframework.kafka.support.serializer.DeserializationException.class);
        handler.setRetryListeners((record,ex,deliveryAttempt)->log.warn("Retry attempt {} for event. topic={}, partition={}, offset={}, error={}",
            deliveryAttempt,record.topic(),record.partition(),record.offset(),ex.getMessage()));
        return handler;
    }
}
