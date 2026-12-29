package com.example.enrollmentservice.service;
import com.example.enrollmentservice.client.*;
import com.example.enrollmentservice.entity.Enrollment;
import com.example.enrollmentservice.exception.EnrollmentNotFoundException;
import com.example.enrollmentservice.repository.EnrollmentRepository;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional
public class EnrollmentService {
    private final EnrollmentRepository repo;
    private final StudentDiscoveryClient studentClient;
    private final CourseDiscoveryClient courseClient;
    public EnrollmentService(EnrollmentRepository repo, StudentDiscoveryClient studentClient, CourseDiscoveryClient courseClient) {
        this.repo = repo; this.studentClient = studentClient; this.courseClient = courseClient;
    }
    @Transactional(readOnly = true) public List<Enrollment> all() { return repo.findAll(); }
    @Transactional(readOnly = true) public Enrollment byId(Long id) { return repo.findById(id).orElseThrow(() -> new EnrollmentNotFoundException(id)); }

    @RateLimiter(name = "enrollmentRateLimiter")
    @Bulkhead(name = "enrollmentBulkhead")
    public Enrollment create(Enrollment e) {
        studentClient.validate(e.getStudentId());
        courseClient.validate(e.getCourseId());
        if (e.getEnrollmentDate() == null) e.setEnrollmentDate(LocalDate.now());
        if (e.getStatus() == null || e.getStatus().isBlank()) e.setStatus("ENROLLED");
        return repo.save(e);
    }

    public Enrollment update(Long id, Enrollment e) {
        Enrollment ex = byId(id); studentClient.validate(e.getStudentId()); courseClient.validate(e.getCourseId());
        ex.setStudentId(e.getStudentId()); ex.setCourseId(e.getCourseId()); ex.setEnrollmentDate(e.getEnrollmentDate()); ex.setStatus(e.getStatus());
        return repo.save(ex);
    }
    public void delete(Long id) { repo.delete(byId(id)); }
}
