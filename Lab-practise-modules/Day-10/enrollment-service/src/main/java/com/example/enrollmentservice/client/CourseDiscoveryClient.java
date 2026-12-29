package com.example.enrollmentservice.client;
import com.example.enrollmentservice.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
@Component
public class CourseDiscoveryClient {
    private final RestTemplate restTemplate;
    public CourseDiscoveryClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }
    public void validate(Long courseId) {
        try { restTemplate.getForEntity("http://COURSE-SERVICE/courses/{id}", Object.class, courseId); }
        catch (HttpClientErrorException ex) { if (ex.getStatusCode() == HttpStatus.NOT_FOUND) throw new InvalidReferenceException("Course not found: " + courseId); throw new ServiceUnavailableException("COURSE-SERVICE error"); }
        catch (RestClientException ex) { throw new ServiceUnavailableException("COURSE-SERVICE unavailable"); }
    }
}
