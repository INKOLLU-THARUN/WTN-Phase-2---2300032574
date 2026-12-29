package com.example.day12.student.service;
import com.example.day12.student.dto.*;
import com.example.day12.student.entity.Student;
import com.example.day12.student.exception.ResourceNotFoundException;
import com.example.day12.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class StudentService {
    private final StudentRepository repository;
    public StudentService(StudentRepository repository){this.repository=repository;}
    public StudentResponse create(StudentRequest request){
        Student s=new Student(request.name(),request.email(),request.department(),request.age());
        return toResponse(repository.save(s));
    }
    public List<StudentResponse> findAll(){return repository.findAll().stream().map(this::toResponse).toList();}
    public StudentResponse findById(Long id){return toResponse(repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Student not found: "+id)));}
    public StudentResponse update(Long id,StudentRequest request){
        Student s=repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Student not found: "+id));
        s.setName(request.name()); s.setEmail(request.email()); s.setDepartment(request.department()); s.setAge(request.age());
        return toResponse(repository.save(s));
    }
    public void delete(Long id){
        if(!repository.existsById(id)) throw new ResourceNotFoundException("Student not found: "+id);
        repository.deleteById(id);
    }
    private StudentResponse toResponse(Student s){return new StudentResponse(s.getId(),s.getName(),s.getEmail(),s.getDepartment(),s.getAge());}
}
