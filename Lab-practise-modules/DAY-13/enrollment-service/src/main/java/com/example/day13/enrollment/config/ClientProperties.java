package com.example.day13.enrollment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.clients")
public class ClientProperties {

    private String studentServiceUrl = "http://STUDENT-SERVICE";
    private String courseServiceUrl = "http://COURSE-SERVICE";
    private Duration timeout = Duration.ofSeconds(3);

    public String getStudentServiceUrl() {
        return studentServiceUrl;
    }

    public void setStudentServiceUrl(String studentServiceUrl) {
        this.studentServiceUrl = studentServiceUrl;
    }

    public String getCourseServiceUrl() {
        return courseServiceUrl;
    }

    public void setCourseServiceUrl(String courseServiceUrl) {
        this.courseServiceUrl = courseServiceUrl;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }
}
