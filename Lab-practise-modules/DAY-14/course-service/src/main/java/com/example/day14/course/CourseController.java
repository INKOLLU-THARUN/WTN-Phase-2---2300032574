package com.example.day14.course;
import java.util.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/courses")
public class CourseController {
  private final Map<Long,Map<String,Object>> courses=new LinkedHashMap<>();
  public CourseController(){courses.put(1L,Map.of("id",1,"name","Java Fundamentals","description","Core Java and OOP"));courses.put(2L,Map.of("id",2,"name","Spring Microservices","description","REST APIs and Spring Cloud")); }
  @GetMapping public Collection<Map<String,Object>> all(){return courses.values();}
  @GetMapping("/{id}") public Map<String,Object> get(@PathVariable Long id){if(!courses.containsKey(id))throw new NoSuchElementException("Course not found");return courses.get(id);}
}
