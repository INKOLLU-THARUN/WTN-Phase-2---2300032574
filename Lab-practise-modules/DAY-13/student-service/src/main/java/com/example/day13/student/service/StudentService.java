package com.example.day13.student.service;

import com.example.day13.student.dto.StudentRequest;
import com.example.day13.student.dto.StudentResponse;
import com.example.day13.student.entity.Student;
import com.example.day13.student.exception.ApiException;
import com.example.day13.student.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_IN_USE", "A student with this email already exists.");
        }
        Student student = new Student();
        apply(student, request);
        return toResponse(repository.save(student));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getRequired(id));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = getRequired(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_IN_USE", "A student with this email already exists.");
        }
        apply(student, request);
        return toResponse(repository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
    }

    private Student getRequired(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    private ApiException notFound(Long id) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Student " + id + " was not found.");
    }

    private void apply(Student student, StudentRequest request) {
        student.setName(request.name().trim());
        student.setEmail(request.email().trim());
        student.setDepartment(request.department().trim());
        student.setAge(request.age());
        student.setMarks(request.marks());
        student.setSkills(request.skills().stream().map(String::trim).toList());
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment(),
                student.getAge(),
                student.getMarks(),
                List.copyOf(student.getSkills()));
    }
}
