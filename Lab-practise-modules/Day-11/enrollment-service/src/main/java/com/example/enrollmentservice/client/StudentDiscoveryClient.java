package com.example.enrollmentservice.client;
import com.example.enrollmentservice.exception.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
@Component
public class StudentDiscoveryClient {
    private static final Logger log = LoggerFactory.getLogger(StudentDiscoveryClient.class);
    private final RestTemplate restTemplate;
    public StudentDiscoveryClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }

    @CircuitBreaker(name = "studentServiceCircuitBreaker", fallbackMethod = "validateFallback")
    @Retry(name = "studentServiceRetry")
    public void validate(Long studentId) {
        log.info("Calling STUDENT-SERVICE via Eureka for studentId={}", studentId);
        try { restTemplate.getForEntity("http://STUDENT-SERVICE/students/{id}", Object.class, studentId); }
        catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) throw new InvalidReferenceException("Student not found: " + studentId);
            throw new ServiceUnavailableException("STUDENT-SERVICE error: " + ex.getStatusCode());
        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException("STUDENT-SERVICE unreachable: " + ex.getMessage());
        }
    }

    public void validateFallback(Long studentId, Throwable ex) {
        if (ex instanceof InvalidReferenceException ire) throw ire;
        log.warn("Fallback triggered for STUDENT-SERVICE studentId={} reason={}", studentId, ex.getMessage());
        throw new ServiceUnavailableException("Cannot validate student " + studentId + "; STUDENT-SERVICE unavailable");
    }
}
