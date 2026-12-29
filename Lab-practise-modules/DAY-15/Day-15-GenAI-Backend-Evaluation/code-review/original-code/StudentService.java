package com.example.student;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class StudentService {
    @Autowired
    private StudentRepository repository;

    public Student create(Student student) {
        return repository.save(student);
    }

    public Student getById(Long id) {
        Optional<Student> student = repository.findById(id);
        return student.get();
    }

    public java.util.List<Student> getAll() {
        return repository.findAll();
    }

    public Student update(Long id, Student student) {
        return repository.save(student);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
