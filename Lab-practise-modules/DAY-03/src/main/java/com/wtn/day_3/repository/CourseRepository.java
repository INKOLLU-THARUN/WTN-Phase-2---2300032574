package com.wtn.day_3.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wtn.day_3.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
