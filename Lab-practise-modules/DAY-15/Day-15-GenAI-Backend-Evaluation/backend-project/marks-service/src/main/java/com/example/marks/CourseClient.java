package com.example.marks;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="COURSE-SERVICE",fallbackFactory=CourseClientFallbackFactory.class)
public interface CourseClient {
 @GetMapping("/api/courses/{id}") Object getCourse(@PathVariable("id") Long id);
}
