package com.example.marks;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
@Component
public class StudentClientFallbackFactory implements FallbackFactory<StudentClient> {
 public StudentClient create(Throwable cause){return id->{throw new ServiceUnavailableException("Student service unavailable");};}
}
