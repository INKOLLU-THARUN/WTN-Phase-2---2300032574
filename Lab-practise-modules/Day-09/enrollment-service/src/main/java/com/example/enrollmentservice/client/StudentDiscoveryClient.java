package com.example.enrollmentservice.client;

import com.example.enrollmentservice.exception.InvalidReferenceException;
import com.example.enrollmentservice.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class StudentDiscoveryClient {
    private static final Logger log = LoggerFactory.getLogger(StudentDiscoveryClient.class);
    private final RestTemplate restTemplate;

    public StudentDiscoveryClient(RestTemplate loadBalancedRestTemplate) {
        this.restTemplate = loadBalancedRestTemplate;
    }

    public void validateStudentExists(Long studentId) {
        try {
            log.info("Discovering STUDENT-SERVICE via Eureka for studentId={}", studentId);
            restTemplate.getForEntity("http://STUDENT-SERVICE/students/{id}", Object.class, studentId);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new InvalidReferenceException("Student not found with id: " + studentId);
            }
            throw new ServiceUnavailableException("STUDENT-SERVICE error: " + ex.getStatusCode());
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("STUDENT-SERVICE unavailable via Eureka");
        }
    }
}
