package com.example.courseservice.service;

import com.example.courseservice.entity.Course;
import com.example.courseservice.exception.*;
import com.example.courseservice.repository.CourseRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }
    @Transactional(readOnly = true) public List<Course> findAll() { return repo.findAll(); }
    @Transactional(readOnly = true) public Course findById(Long id) { return repo.findById(id).orElseThrow(() -> new CourseNotFoundException(id)); }
    public Course create(Course c) {
        if (repo.existsByCourseCode(c.getCourseCode())) throw new DuplicateCourseException(c.getCourseCode());
        return repo.save(c);
    }
    public Course update(Long id, Course c) {
        Course e = findById(id);
        e.setCourseName(c.getCourseName()); e.setCourseCode(c.getCourseCode()); e.setDuration(c.getDuration()); e.setFees(c.getFees());
        return repo.save(e);
    }
    public void delete(Long id) { repo.delete(findById(id)); }
}
