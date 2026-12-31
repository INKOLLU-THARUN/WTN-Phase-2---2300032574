package com.wtn.day_2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wtn.day_2.model.Student;

public interface StudentRepository extends JpaRepository<Student, Integer> {

	List<Student> findByDepartment(String department);

	List<Student> findByStudentName(String studentName);

	List<Student> findByMarksGreaterThan(double marks);
}
