package com.example.enrollmentservice.client;
import com.example.enrollmentservice.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
@Component
public class StudentDiscoveryClient {
    private final RestTemplate restTemplate;
    public StudentDiscoveryClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }
    public void validate(Long studentId) {
        try { restTemplate.getForEntity("http://STUDENT-SERVICE/students/{id}", Object.class, studentId); }
        catch (HttpClientErrorException ex) { if (ex.getStatusCode() == HttpStatus.NOT_FOUND) throw new InvalidReferenceException("Student not found: " + studentId); throw new ServiceUnavailableException("STUDENT-SERVICE error"); }
        catch (RestClientException ex) { throw new ServiceUnavailableException("STUDENT-SERVICE unavailable"); }
    }
}
