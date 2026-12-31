package com.wtn.day_2.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wtn.day_2.model.Student;
import com.wtn.day_2.repository.StudentRepository;

@RestController
@RequestMapping("/students")
public class StudentController {

	private final StudentRepository studentRepository;

	public StudentController(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	@GetMapping
	public List<Student> getAllStudents() {
		return studentRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Student> getStudentById(@PathVariable Integer id) {
		return studentRepository.findById(id)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Student> addStudent(@RequestBody Student student) {
		Student savedStudent = studentRepository.save(student);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
		if (!studentRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}

		studentRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/department/{department}")
	public List<Student> getStudentsByDepartment(@PathVariable String department) {
		return studentRepository.findByDepartment(department);
	}

	@GetMapping("/name/{studentName}")
	public List<Student> getStudentsByName(@PathVariable String studentName) {
		return studentRepository.findByStudentName(studentName);
	}

	@GetMapping("/marks-greater-than/{marks}")
	public List<Student> getStudentsWithMarksGreaterThan(@PathVariable double marks) {
		return studentRepository.findByMarksGreaterThan(marks);
	}
}
