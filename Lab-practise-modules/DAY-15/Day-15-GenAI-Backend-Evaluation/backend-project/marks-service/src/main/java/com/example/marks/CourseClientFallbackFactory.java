package com.example.marks;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
@Component
public class CourseClientFallbackFactory implements FallbackFactory<CourseClient> {
 public CourseClient create(Throwable cause){return id->{throw new ServiceUnavailableException("Course service unavailable");};}
}
