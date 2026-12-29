package com.example.day12.enrollment.controller;
import com.example.day12.enrollment.dto.*;
import com.example.day12.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/enrollments")
public class EnrollmentController {
    private final EnrollmentService service;
    public EnrollmentController(EnrollmentService service){this.service=service;}
    @PostMapping public ResponseEntity<EnrollmentResponse> create(@Valid @RequestBody EnrollmentRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
    @GetMapping public List<EnrollmentResponse> all(){return service.findAll();}
    @GetMapping("/{id}") public EnrollmentResponse one(@PathVariable Long id){return service.findById(id);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
