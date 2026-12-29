package com.example.course;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/courses")
public class CourseController {
 private final CourseService service;
 public CourseController(CourseService service){this.service=service;}
 @PostMapping public ResponseEntity<Course> create(@Valid @RequestBody Course c){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(c));}
 @GetMapping public Page<Course> all(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="id") String sort){return service.all(PageRequest.of(page,size,Sort.by(sort)));}
 @GetMapping("/{id}") public Course get(@PathVariable Long id){return service.get(id);}
 @PutMapping("/{id}") public Course update(@PathVariable Long id,@Valid @RequestBody Course c){return service.update(id,c);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
 @GetMapping("/department/{department}") public Page<Course> department(@PathVariable String department,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.department(department,PageRequest.of(page,size));}
 @GetMapping("/search") public Page<Course> search(@RequestParam String name,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.search(name,PageRequest.of(page,size));}
 @GetMapping("/instructor/{instructor}") public Page<Course> instructor(@PathVariable String instructor,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.instructor(instructor,PageRequest.of(page,size));}
}
