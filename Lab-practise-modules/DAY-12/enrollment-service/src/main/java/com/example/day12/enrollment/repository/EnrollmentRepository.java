package com.example.day12.enrollment.repository;
import com.example.day12.enrollment.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {}
