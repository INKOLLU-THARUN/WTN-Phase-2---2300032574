package com.wtn.day_1.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wtn.day_1.model.Student;

@RestController
@RequestMapping("/students")
public class StudentController {

	private final List<Student> students = new ArrayList<>(List.of(
			new Student(101, "Rahul", "CSE", "rahul@example.com", 85),
			new Student(102, "Asrith", "AIDS", "asrith@example.com", 90)));

	@GetMapping
	public List<Student> getAllStudents() {
		return students;
	}

	@GetMapping("/{id}")
	public ResponseEntity<Student> getStudentById(@PathVariable int id) {
		return findStudent(id)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Student> addStudent(@RequestBody Student student) {
		students.add(student);
		return ResponseEntity.status(HttpStatus.CREATED).body(student);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Student> updateStudent(@PathVariable int id, @RequestBody Student updatedStudent) {
		return findStudent(id)
				.map(student -> {
					student.setStudentName(updatedStudent.getStudentName());
					student.setDepartment(updatedStudent.getDepartment());
					student.setEmail(updatedStudent.getEmail());
					student.setMarks(updatedStudent.getMarks());
					return ResponseEntity.ok(student);
				})
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteStudent(@PathVariable int id) {
		boolean removed = students.removeIf(student -> student.getStudentId() == id);
		return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	private java.util.Optional<Student> findStudent(int id) {
		return students.stream()
				.filter(student -> student.getStudentId() == id)
				.findFirst();
	}
}
