package com.example.enrollmentservice.controller;

import com.example.enrollmentservice.entity.Enrollment;
import com.example.enrollmentservice.service.EnrollmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {
    private final EnrollmentService service;
    public EnrollmentController(EnrollmentService service) { this.service = service; }
    @GetMapping public ResponseEntity<List<Enrollment>> all() { return ResponseEntity.ok(service.findAll()); }
    @GetMapping("/{id}") public ResponseEntity<Enrollment> one(@PathVariable Long id) { return ResponseEntity.ok(service.findById(id)); }
    @PostMapping public ResponseEntity<Enrollment> create(@Valid @RequestBody Enrollment e) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(e)); }
    @PutMapping("/{id}") public ResponseEntity<Enrollment> update(@PathVariable Long id, @Valid @RequestBody Enrollment e) { return ResponseEntity.ok(service.update(id, e)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
