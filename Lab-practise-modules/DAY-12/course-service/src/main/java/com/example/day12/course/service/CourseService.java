package com.example.day12.course.service;
import com.example.day12.course.dto.*;
import com.example.day12.course.entity.Course;
import com.example.day12.course.exception.ResourceNotFoundException;
import com.example.day12.course.repository.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CourseService {
    private final CourseRepository repository;
    public CourseService(CourseRepository repository){this.repository=repository;}
    public CourseResponse create(CourseRequest r){return toResponse(repository.save(new Course(r.courseName(),r.description(),r.duration(),r.instructor())));}
    public List<CourseResponse> findAll(){return repository.findAll().stream().map(this::toResponse).toList();}
    public CourseResponse findById(Long id){return toResponse(repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Course not found: "+id))); }
    public CourseResponse update(Long id,CourseRequest r){Course c=repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Course not found: "+id));c.setCourseName(r.courseName());c.setDescription(r.description());c.setDuration(r.duration());c.setInstructor(r.instructor());return toResponse(repository.save(c));}
    public void delete(Long id){if(!repository.existsById(id))throw new ResourceNotFoundException("Course not found: "+id);repository.deleteById(id);}
    private CourseResponse toResponse(Course c){return new CourseResponse(c.getId(),c.getCourseName(),c.getDescription(),c.getDuration(),c.getInstructor());}
}
