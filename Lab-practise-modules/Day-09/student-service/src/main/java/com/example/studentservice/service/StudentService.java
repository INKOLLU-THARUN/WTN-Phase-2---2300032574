package com.example.studentservice.service;

import com.example.studentservice.entity.Student;
import com.example.studentservice.exception.*;
import com.example.studentservice.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository repo;
    public StudentService(StudentRepository repo) { this.repo = repo; }
    @Transactional(readOnly = true) public List<Student> findAll() { return repo.findAll(); }
    @Transactional(readOnly = true) public Student findById(Long id) { return repo.findById(id).orElseThrow(() -> new StudentNotFoundException(id)); }
    public Student create(Student s) {
        if (repo.existsByEmail(s.getEmail())) throw new DuplicateStudentException(s.getEmail());
        return repo.save(s);
    }
    public Student update(Long id, Student s) {
        Student e = findById(id);
        e.setStudentName(s.getStudentName()); e.setEmail(s.getEmail()); e.setDepartment(s.getDepartment()); e.setMarks(s.getMarks());
        return repo.save(e);
    }
    public void delete(Long id) { repo.delete(findById(id)); }
}
