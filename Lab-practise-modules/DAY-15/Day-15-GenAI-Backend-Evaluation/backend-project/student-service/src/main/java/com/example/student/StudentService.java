package com.example.student;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Student create(Student student) {
        if (student == null) throw new IllegalArgumentException("Student is required");
        if (repository.existsByEmail(student.getEmail())) {
            throw new DataIntegrityViolationException("Email already exists");
        }
        return repository.save(student);
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        validateId(id);
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Student> getAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Student> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name == null ? "" : name);
    }

    @Transactional(readOnly=true)
    public Page<Student> getAll(Pageable pageable) { return repository.findAll(pageable); }

    @Transactional(readOnly=true)
    public Page<Student> searchByName(String name, Pageable pageable) {
        return repository.findByNameContainingIgnoreCase(name == null ? "" : name, pageable);
    }

    @Transactional(readOnly=true)
    public Page<Student> getByDepartment(String department, Pageable pageable) {
        return repository.findByDepartmentIgnoreCase(department, pageable);
    }

    @Transactional
    public Student update(Long id, Student changes) {
        validateId(id);
        Student existing = getById(id);
        existing.setName(changes.getName());
        existing.setEmail(changes.getEmail());
        existing.setDepartment(changes.getDepartment());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        validateId(id);
        if (!repository.existsById(id)) throw new StudentNotFoundException(id);
        repository.deleteById(id);
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Student ID must be positive");
    }
}
