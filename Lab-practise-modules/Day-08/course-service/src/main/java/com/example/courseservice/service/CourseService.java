package com.example.courseservice.service;

import com.example.courseservice.entity.Course;
import com.example.courseservice.exception.CourseNotFoundException;
import com.example.courseservice.exception.DuplicateCourseException;
import com.example.courseservice.repository.CourseRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Course getCourseById(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
    }

    public Course createCourse(Course course) {
        if (courseRepository.existsByCourseCode(course.getCourseCode())) {
            throw new DuplicateCourseException(course.getCourseCode());
        }
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, Course updated) {
        Course existing = courseRepository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
        if (!existing.getCourseCode().equalsIgnoreCase(updated.getCourseCode())
                && courseRepository.existsByCourseCode(updated.getCourseCode())) {
            throw new DuplicateCourseException(updated.getCourseCode());
        }
        existing.setCourseName(updated.getCourseName());
        existing.setCourseCode(updated.getCourseCode());
        existing.setDescription(updated.getDescription());
        existing.setDuration(updated.getDuration());
        existing.setDepartment(updated.getDepartment());
        return courseRepository.save(existing);
    }

    public void deleteCourse(Long id) {
        Course existing = courseRepository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
        courseRepository.delete(existing);
    }
}
