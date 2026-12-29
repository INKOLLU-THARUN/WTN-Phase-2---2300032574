package com.example.enrollmentservice.service;

import com.example.enrollmentservice.client.CourseClient;
import com.example.enrollmentservice.client.StudentClient;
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

    private final EnrollmentRepository enrollmentRepository;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentClient studentClient,
            CourseClient courseClient
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id).orElseThrow(() -> new EnrollmentNotFoundException(id));
    }

    public Enrollment createEnrollment(Enrollment enrollment) {
        studentClient.validateStudentExists(enrollment.getStudentId());
        courseClient.validateCourseExists(enrollment.getCourseId());
        if (enrollment.getEnrollmentDate() == null) {
            enrollment.setEnrollmentDate(LocalDate.now());
        }
        if (enrollment.getStatus() == null || enrollment.getStatus().isBlank()) {
            enrollment.setStatus("ENROLLED");
        }
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment updateEnrollment(Long id, Enrollment updated) {
        Enrollment existing = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException(id));
        studentClient.validateStudentExists(updated.getStudentId());
        courseClient.validateCourseExists(updated.getCourseId());
        existing.setStudentId(updated.getStudentId());
        existing.setCourseId(updated.getCourseId());
        existing.setEnrollmentDate(updated.getEnrollmentDate());
        existing.setStatus(updated.getStatus());
        return enrollmentRepository.save(existing);
    }

    public void deleteEnrollment(Long id) {
        Enrollment existing = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException(id));
        enrollmentRepository.delete(existing);
    }
}
