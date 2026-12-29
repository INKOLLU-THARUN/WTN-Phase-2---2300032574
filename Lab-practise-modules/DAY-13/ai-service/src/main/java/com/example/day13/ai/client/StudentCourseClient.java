package com.example.day13.ai.client;

import com.example.day13.ai.config.AiProperties;
import com.example.day13.ai.exception.ApiException;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Component
public class StudentCourseClient {
    private final WebClient studentClient;
    private final WebClient courseClient;
    private final AiProperties properties;

    public StudentCourseClient(@LoadBalanced WebClient.Builder builder, AiProperties properties) {
        this.studentClient = builder.clone().baseUrl(properties.getServices().getStudentUrl()).build();
        this.courseClient = builder.clone().baseUrl(properties.getServices().getCourseUrl()).build();
        this.properties = properties;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getStudent(Long studentId) {
        try {
            return studentClient.get().uri("/students/{id}", studentId).retrieve()
                    .bodyToMono(Map.class)
                    .timeout(properties.getServices().getTimeout())
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            throw new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student " + studentId + " was not found.");
        } catch (RuntimeException ex) {
            throw unavailable("Student");
        }
    }

    @SuppressWarnings("unchecked")
    public List<String> getAvailableCourses() {
        try {
            List<Map> courses = courseClient.get().uri("/courses").retrieve()
                    .bodyToFlux(Map.class)
                    .timeout(properties.getServices().getTimeout())
                    .collectList()
                    .block();
            if (courses == null) return List.of();
            return courses.stream()
                    .map(course -> String.valueOf(course.getOrDefault("courseName", "Unnamed course")))
                    .toList();
        } catch (RuntimeException ex) {
            throw unavailable("Course");
        }
    }

    private ApiException unavailable(String service) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "DOWNSTREAM_UNAVAILABLE",
                service + " service is unavailable.");
    }
}
