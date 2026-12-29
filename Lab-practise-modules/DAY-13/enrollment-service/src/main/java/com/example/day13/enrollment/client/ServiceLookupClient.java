package com.example.day13.enrollment.client;

import com.example.day13.enrollment.config.ClientProperties;
import com.example.day13.enrollment.exception.ApiException;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Component
public class ServiceLookupClient {

    private final WebClient studentClient;
    private final WebClient courseClient;
    private final Duration timeout;

    public ServiceLookupClient(@LoadBalanced WebClient.Builder builder, ClientProperties properties) {
        this.studentClient = builder.clone().baseUrl(properties.getStudentServiceUrl()).build();
        this.courseClient = builder.clone().baseUrl(properties.getCourseServiceUrl()).build();
        this.timeout = properties.getTimeout();
    }

    public boolean studentExists(Long studentId) {
        return exists(studentClient, "/students/{id}", studentId, "Student service");
    }

    public boolean courseExists(Long courseId) {
        return exists(courseClient, "/courses/{id}", courseId, "Course service");
    }

    private boolean exists(WebClient client, String uri, Long id, String serviceName) {
        try {
            client.get()
                    .uri(uri, id)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(timeout)
                    .block();
            return true;
        } catch (WebClientResponseException.NotFound ex) {
            return false;
        } catch (WebClientResponseException ex) {
            throw unavailable(serviceName);
        } catch (RuntimeException ex) {
            if (isTimeout(ex)) {
                throw new ApiException(HttpStatus.GATEWAY_TIMEOUT, "DOWNSTREAM_TIMEOUT", serviceName + " did not respond in time.");
            }
            throw unavailable(serviceName);
        }
    }

    private ApiException unavailable(String serviceName) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "DOWNSTREAM_UNAVAILABLE", serviceName + " is unavailable.");
    }

    private boolean isTimeout(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof TimeoutException) {
                return true;
            }
            String name = current.getClass().getSimpleName();
            if (name.contains("Timeout")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
