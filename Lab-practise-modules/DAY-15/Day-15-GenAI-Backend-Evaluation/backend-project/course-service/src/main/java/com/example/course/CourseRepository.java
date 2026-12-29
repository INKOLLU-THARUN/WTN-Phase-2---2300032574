package com.example.course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepository extends JpaRepository<Course,Long> {
 Page<Course> findByDepartmentIgnoreCase(String department, Pageable pageable);
 Page<Course> findByInstructorIgnoreCase(String instructor, Pageable pageable);
 Page<Course> findByCourseNameContainingIgnoreCase(String name, Pageable pageable);
}
