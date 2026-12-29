package com.example.courseservice.service;
import com.example.courseservice.entity.Course;
import com.example.courseservice.exception.CourseNotFoundException;
import com.example.courseservice.repository.CourseRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }
    @Transactional(readOnly = true) public List<Course> all() { return repo.findAll(); }
    @Transactional(readOnly = true) public Course byId(Long id) { return repo.findById(id).orElseThrow(() -> new CourseNotFoundException(id)); }
    public Course create(Course c) { return repo.save(c); }
    public Course update(Long id, Course c) { Course e = byId(id); e.setCourseName(c.getCourseName()); e.setCourseCode(c.getCourseCode()); e.setDuration(c.getDuration()); e.setFees(c.getFees()); return repo.save(e); }
    public void delete(Long id) { repo.delete(byId(id)); }
}
