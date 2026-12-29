package com.example.day12.student.controller;
import com.example.day12.student.dto.*;
import com.example.day12.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service){this.service=service;}
    @PostMapping public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @GetMapping public List<StudentResponse> findAll(){return service.findAll();}
    @GetMapping("/{id}") public StudentResponse findById(@PathVariable Long id){return service.findById(id);}
    @PutMapping("/{id}") public StudentResponse update(@PathVariable Long id,@Valid @RequestBody StudentRequest request){return service.update(id,request);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
