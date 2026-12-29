package com.example.enrollmentservice.service;

import com.example.enrollmentservice.client.*;
import com.example.enrollmentservice.entity.Enrollment;
import com.example.enrollmentservice.exception.EnrollmentNotFoundException;
import com.example.enrollmentservice.repository.EnrollmentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EnrollmentService {
    private final EnrollmentRepository repo;
    private final StudentDiscoveryClient studentClient;
    private final CourseDiscoveryClient courseClient;

    public EnrollmentService(EnrollmentRepository repo, StudentDiscoveryClient studentClient, CourseDiscoveryClient courseClient) {
        this.repo = repo; this.studentClient = studentClient; this.courseClient = courseClient;
    }
    @Transactional(readOnly = true) public List<Enrollment> findAll() { return repo.findAll(); }
    @Transactional(readOnly = true) public Enrollment findById(Long id) { return repo.findById(id).orElseThrow(() -> new EnrollmentNotFoundException(id)); }
    public Enrollment create(Enrollment e) {
        studentClient.validateStudentExists(e.getStudentId());
        courseClient.validateCourseExists(e.getCourseId());
        if (e.getEnrollmentDate() == null) e.setEnrollmentDate(LocalDate.now());
        if (e.getStatus() == null || e.getStatus().isBlank()) e.setStatus("ENROLLED");
        return repo.save(e);
    }
    public Enrollment update(Long id, Enrollment e) {
        Enrollment existing = findById(id);
        studentClient.validateStudentExists(e.getStudentId());
        courseClient.validateCourseExists(e.getCourseId());
        existing.setStudentId(e.getStudentId()); existing.setCourseId(e.getCourseId());
        existing.setEnrollmentDate(e.getEnrollmentDate()); existing.setStatus(e.getStatus());
        return repo.save(existing);
    }
    public void delete(Long id) { repo.delete(findById(id)); }
}
