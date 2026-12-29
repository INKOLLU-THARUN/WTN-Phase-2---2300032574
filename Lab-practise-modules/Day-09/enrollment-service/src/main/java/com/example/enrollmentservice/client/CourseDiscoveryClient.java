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
public class CourseDiscoveryClient {
    private static final Logger log = LoggerFactory.getLogger(CourseDiscoveryClient.class);
    private final RestTemplate restTemplate;

    public CourseDiscoveryClient(RestTemplate loadBalancedRestTemplate) {
        this.restTemplate = loadBalancedRestTemplate;
    }

    public void validateCourseExists(Long courseId) {
        try {
            log.info("Discovering COURSE-SERVICE via Eureka for courseId={}", courseId);
            restTemplate.getForEntity("http://COURSE-SERVICE/courses/{id}", Object.class, courseId);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new InvalidReferenceException("Course not found with id: " + courseId);
            }
            throw new ServiceUnavailableException("COURSE-SERVICE error: " + ex.getStatusCode());
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("COURSE-SERVICE unavailable via Eureka");
        }
    }
}
