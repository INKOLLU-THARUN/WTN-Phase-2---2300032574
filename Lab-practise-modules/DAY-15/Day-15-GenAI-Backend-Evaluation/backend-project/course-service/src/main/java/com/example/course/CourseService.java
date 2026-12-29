package com.example.course;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CourseService {
 private final CourseRepository repository;
 public CourseService(CourseRepository repository){this.repository=repository;}
 @Transactional public Course create(Course c){return repository.save(c);}
 @Transactional(readOnly=true) public Course get(Long id){return repository.findById(id).orElseThrow(()->new CourseNotFoundException(id));}
 @Transactional(readOnly=true) public Page<Course> all(Pageable p){return repository.findAll(p);}
 @Transactional public Course update(Long id,Course c){Course e=get(id);e.setCourseCode(c.getCourseCode());e.setCourseName(c.getCourseName());e.setDescription(c.getDescription());e.setDepartment(c.getDepartment());e.setCredits(c.getCredits());e.setDuration(c.getDuration());e.setInstructor(c.getInstructor());e.setActive(c.isActive());return repository.save(e);}
 @Transactional public void delete(Long id){if(!repository.existsById(id))throw new CourseNotFoundException(id);repository.deleteById(id);}
 @Transactional(readOnly=true) public Page<Course> department(String d,Pageable p){return repository.findByDepartmentIgnoreCase(d,p);}
 @Transactional(readOnly=true) public Page<Course> search(String n,Pageable p){return repository.findByCourseNameContainingIgnoreCase(n,p);}
 @Transactional(readOnly=true) public Page<Course> instructor(String i,Pageable p){return repository.findByInstructorIgnoreCase(i,p);}
}
