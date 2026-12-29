package com.example.day13.enrollment.service;

import com.example.day13.enrollment.client.ServiceLookupClient;
import com.example.day13.enrollment.dto.EnrollmentRequest;
import com.example.day13.enrollment.dto.EnrollmentResponse;
import com.example.day13.enrollment.entity.Enrollment;
import com.example.day13.enrollment.exception.ApiException;
import com.example.day13.enrollment.repository.EnrollmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository repository;
    private final ServiceLookupClient lookupClient;

    public EnrollmentService(EnrollmentRepository repository, ServiceLookupClient lookupClient) {
        this.repository = repository;
        this.lookupClient = lookupClient;
    }

    @Transactional
    public EnrollmentResponse create(EnrollmentRequest request) {
        if (!lookupClient.studentExists(request.studentId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student " + request.studentId() + " was not found.");
        }
        if (!lookupClient.courseExists(request.courseId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND", "Course " + request.courseId() + " was not found.");
        }
        if (repository.existsByStudentIdAndCourseId(request.studentId(), request.courseId())) {
            throw new ApiException(HttpStatus.CONFLICT, "CONFLICT", "This student is already enrolled in the course.");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(request.studentId());
        enrollment.setCourseId(request.courseId());
        enrollment.setEnrollmentDate(request.enrollmentDate() == null ? Instant.now() : request.enrollmentDate());
        enrollment.setStatus(request.status() == null || request.status().isBlank() ? "ENROLLED" : request.status());
        return toResponse(repository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse findById(Long id) {
        return toResponse(getRequired(id));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Enrollment " + id + " was not found.");
        }
        repository.deleteById(id);
    }

    private Enrollment getRequired(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Enrollment " + id + " was not found."));
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getCourseId(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus());
    }
}
