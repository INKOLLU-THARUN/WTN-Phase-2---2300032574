package com.example.studentservice.service;

import com.example.studentservice.entity.Student;
import com.example.studentservice.exception.DuplicateStudentException;
import com.example.studentservice.exception.StudentNotFoundException;
import com.example.studentservice.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    public Student createStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateStudentException(student.getEmail());
        }
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Student updated) {
        Student existing = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        if (!existing.getEmail().equalsIgnoreCase(updated.getEmail())
                && studentRepository.existsByEmail(updated.getEmail())) {
            throw new DuplicateStudentException(updated.getEmail());
        }
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setDepartment(updated.getDepartment());
        existing.setAge(updated.getAge());
        existing.setPhone(updated.getPhone());
        return studentRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        Student existing = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        studentRepository.delete(existing);
    }
}
