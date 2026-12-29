package com.example.studentmanagement.service;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.*;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class StudentService {
 private final StudentRepository repo;
 public StudentService(StudentRepository repo){this.repo=repo;}
 @Transactional(readOnly=true) public List<Student> getAllStudents(){return repo.findAll();}
 @Transactional(readOnly=true) public Student getStudentById(Long id){return repo.findById(id).orElseThrow(()->new StudentNotFoundException(id));}
 public Student createStudent(Student s){validateMarks(s.getMarks()); if(repo.existsByEmailIgnoreCase(s.getEmail())) throw new DuplicateStudentException(s.getEmail()); return repo.save(s);}
 public Student updateStudent(Long id,Student input){
  validateMarks(input.getMarks()); Student old=getStudentById(id);
  if(!old.getEmail().equalsIgnoreCase(input.getEmail()) && repo.existsByEmailIgnoreCase(input.getEmail())) throw new DuplicateStudentException(input.getEmail());
  old.setStudentName(input.getStudentName()); old.setDepartment(input.getDepartment()); old.setEmail(input.getEmail()); old.setMarks(input.getMarks());
  return repo.save(old);
 }
 public void deleteStudent(Long id){repo.delete(getStudentById(id));}
 private void validateMarks(Integer marks){if(marks==null || marks<0 || marks>100) throw new InvalidMarksException(marks);}
}
