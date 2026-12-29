package com.example.enrollmentservice.client;

import com.example.enrollmentservice.exception.InvalidReferenceException;
import com.example.enrollmentservice.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class CourseClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public CourseClient(RestTemplate restTemplate, @Value("${services.course.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void validateCourseExists(Long courseId) {
        try {
            restTemplate.getForEntity(baseUrl + "/courses/{id}", Object.class, courseId);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new InvalidReferenceException("Course not found with id: " + courseId);
            }
            throw new ServiceUnavailableException("Course Service returned error: " + ex.getStatusCode());
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Course Service is currently unavailable");
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("Failed to reach Course Service");
        }
    }
}
