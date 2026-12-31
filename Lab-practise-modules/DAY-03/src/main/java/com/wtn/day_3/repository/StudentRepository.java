package com.wtn.day_3.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wtn.day_3.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

	@Query("select s from Student s where s.department.departmentId = :departmentId")
	Page<Student> findByDepartmentId(@Param("departmentId") Long departmentId, Pageable pageable);

	@Query("select s from Student s where s.marks >= :minimumMarks")
	Page<Student> findByMinimumMarks(@Param("minimumMarks") double minimumMarks, Pageable pageable);

	@Query("""
			select distinct s from Student s
			left join fetch s.address
			left join fetch s.department
			left join fetch s.courses
			where s.studentId = :studentId
			""")
	Optional<Student> findDetailsById(@Param("studentId") Long studentId);

	List<Student> findAllByOrderByStudentNameAsc();

	List<Student> findAllByOrderByMarksDesc();
}
