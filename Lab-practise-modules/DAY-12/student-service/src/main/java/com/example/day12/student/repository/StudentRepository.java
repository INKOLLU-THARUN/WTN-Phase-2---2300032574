package com.example.day12.student.repository;
import com.example.day12.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StudentRepository extends JpaRepository<Student,Long> {}
