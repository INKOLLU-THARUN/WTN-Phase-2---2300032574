package com.example.studentmanagement.controller;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/students")
public class StudentController {
 private final StudentService service;
 public StudentController(StudentService service){this.service=service;}
 @GetMapping public ResponseEntity<List<Student>> all(){return ResponseEntity.ok(service.getAllStudents());}
 @GetMapping("/{id}") public ResponseEntity<Student> one(@PathVariable Long id){return ResponseEntity.ok(service.getStudentById(id));}
 @PostMapping public ResponseEntity<Student> create(@Valid @RequestBody Student s){return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(s));}
 @PutMapping("/{id}") public ResponseEntity<Student> update(@PathVariable Long id,@Valid @RequestBody Student s){return ResponseEntity.ok(service.updateStudent(id,s));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.deleteStudent(id);return ResponseEntity.noContent().build();}
}
