package com.example.day12.course.repository;
import com.example.day12.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepository extends JpaRepository<Course,Long> {}
