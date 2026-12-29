package com.example.enrollmentservice.client;
import com.example.enrollmentservice.exception.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
@Component
public class CourseDiscoveryClient {
    private static final Logger log = LoggerFactory.getLogger(CourseDiscoveryClient.class);
    private final RestTemplate restTemplate;
    public CourseDiscoveryClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }

    @CircuitBreaker(name = "courseServiceCircuitBreaker", fallbackMethod = "validateFallback")
    @Retry(name = "courseServiceRetry")
    public void validate(Long courseId) {
        log.info("Calling COURSE-SERVICE via Eureka for courseId={}", courseId);
        try { restTemplate.getForEntity("http://COURSE-SERVICE/courses/{id}", Object.class, courseId); }
        catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) throw new InvalidReferenceException("Course not found: " + courseId);
            throw new ServiceUnavailableException("COURSE-SERVICE error: " + ex.getStatusCode());
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("COURSE-SERVICE unreachable: " + ex.getMessage());
        }
    }

    public void validateFallback(Long courseId, Throwable ex) {
        if (ex instanceof InvalidReferenceException ire) throw ire;
        log.warn("Fallback triggered for COURSE-SERVICE courseId={} reason={}", courseId, ex.getMessage());
        throw new ServiceUnavailableException("Cannot validate course " + courseId + "; COURSE-SERVICE unavailable");
    }
}
