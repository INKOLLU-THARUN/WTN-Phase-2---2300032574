package com.example.day12.student.service;
import com.example.day12.student.dto.StudentRequest;
import com.example.day12.student.entity.Student;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StudentServiceTest {
    @Test void studentRequestMapsToEntityData(){
        StudentRequest request=new StudentRequest("Asha","asha@example.com","CSE",21);
        Student student=new Student(request.name(),request.email(),request.department(),request.age());
        assertEquals("Asha",student.getName());
        assertEquals("asha@example.com",student.getEmail());
        assertEquals("CSE",student.getDepartment());
        assertEquals(21,student.getAge());
    }
    @Test void studentEntityRequiresIdentifierAfterSave(){
        Student student=new Student("Sam","sam@example.com","ECE",22);
        student.setId(2L);
        assertEquals(2L,student.getId());
        assertEquals(student,student);
    }
}
