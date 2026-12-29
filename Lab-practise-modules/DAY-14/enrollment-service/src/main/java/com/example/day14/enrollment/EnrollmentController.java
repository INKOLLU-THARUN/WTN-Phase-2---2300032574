package com.example.day14.enrollment;
import java.util.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/enrollments")
public class EnrollmentController {
  private final List<Map<String,Object>> enrollments=new ArrayList<>(List.of(Map.of("id",1,"studentId",1,"courseId",1)));
  @GetMapping public List<Map<String,Object>> all(){return enrollments;}
  @PostMapping public Map<String,Object> create(@RequestBody Map<String,Object> body){body.put("id",enrollments.size()+1);enrollments.add(body);return body;}
}
