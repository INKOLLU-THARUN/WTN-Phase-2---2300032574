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
public class StudentClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public StudentClient(RestTemplate restTemplate, @Value("${services.student.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void validateStudentExists(Long studentId) {
        try {
            restTemplate.getForEntity(baseUrl + "/students/{id}", Object.class, studentId);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new InvalidReferenceException("Student not found with id: " + studentId);
            }
            throw new ServiceUnavailableException("Student Service returned error: " + ex.getStatusCode());
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("Student Service is currently unavailable");
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("Failed to reach Student Service");
        }
    }
}
