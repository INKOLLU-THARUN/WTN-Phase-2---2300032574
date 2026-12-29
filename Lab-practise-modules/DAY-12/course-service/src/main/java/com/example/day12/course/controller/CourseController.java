package com.example.day12.course.controller;
import com.example.day12.course.dto.*;
import com.example.day12.course.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service){this.service=service;}
    @PostMapping public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
    @GetMapping public List<CourseResponse> all(){return service.findAll();}
    @GetMapping("/{id}") public CourseResponse one(@PathVariable Long id){return service.findById(id);}
    @PutMapping("/{id}") public CourseResponse update(@PathVariable Long id,@Valid @RequestBody CourseRequest r){return service.update(id,r);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
