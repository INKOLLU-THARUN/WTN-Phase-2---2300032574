package com.example.marks;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="STUDENT-SERVICE",fallbackFactory=StudentClientFallbackFactory.class)
public interface StudentClient {
 @GetMapping("/api/students/{id}") Object getStudent(@PathVariable("id") Long id);
}
