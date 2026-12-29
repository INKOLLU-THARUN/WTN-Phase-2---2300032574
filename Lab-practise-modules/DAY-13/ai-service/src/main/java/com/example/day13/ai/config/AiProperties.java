package com.example.day13.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public class AiProperties {
    private Ai ai = new Ai();
    private Services services = new Services();

    public Ai getAi() { return ai; }
    public void setAi(Ai ai) { this.ai = ai; }
    public Services getServices() { return services; }
    public void setServices(Services services) { this.services = services; }

    public static class Ai {
        private String mode = "mock";
        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
    }

    public static class Services {
        private Duration timeout = Duration.ofSeconds(3);
        private String studentUrl = "http://STUDENT-SERVICE";
        private String courseUrl = "http://COURSE-SERVICE";

        public Duration getTimeout() { return timeout; }
        public void setTimeout(Duration timeout) { this.timeout = timeout; }
        public String getStudentUrl() { return studentUrl; }
        public void setStudentUrl(String studentUrl) { this.studentUrl = studentUrl; }
        public String getCourseUrl() { return courseUrl; }
        public void setCourseUrl(String courseUrl) { this.courseUrl = courseUrl; }
    }
}
