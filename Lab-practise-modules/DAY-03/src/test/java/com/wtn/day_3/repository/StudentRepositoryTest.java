package com.wtn.day_3.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.wtn.day_3.model.Address;
import com.wtn.day_3.model.Course;
import com.wtn.day_3.model.Department;
import com.wtn.day_3.model.Student;

@SpringBootTest
@Transactional
class StudentRepositoryTest {

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private DepartmentRepository departmentRepository;

	@Autowired
	private CourseRepository courseRepository;

	@Test
	void paginatesAndSortsStudentsByName() {
		Department department = departmentRepository.save(new Department("Engineering"));
		studentRepository.save(student("Zoe", 82, department));
		studentRepository.save(student("Amir", 91, department));
		studentRepository.save(student("Mei", 75, department));

		Page<Student> firstPage = studentRepository.findAll(
				PageRequest.of(0, 2, Sort.by("studentName").ascending()));

		assertThat(firstPage.getTotalElements()).isEqualTo(3);
		assertThat(firstPage.getContent()).extracting(Student::getStudentName)
				.containsExactly("Amir", "Mei");
		assertThat(studentRepository.findAllByOrderByMarksDesc())
				.extracting(Student::getMarks).containsExactly(91.0, 82.0, 75.0);
	}

	@Test
	void jpqlFiltersStudentsByDepartmentAndMinimumMarks() {
		Department engineering = departmentRepository.save(new Department("Engineering"));
		Department science = departmentRepository.save(new Department("Science"));
		studentRepository.save(student("Ravi", 90, engineering));
		studentRepository.save(student("Ana", 70, engineering));
		studentRepository.save(student("Lee", 95, science));

		Page<Student> departmentStudents = studentRepository.findByDepartmentId(
				engineering.getDepartmentId(), PageRequest.of(0, 10));
		Page<Student> highScorers = studentRepository.findByMinimumMarks(
				85, PageRequest.of(0, 10, Sort.by("marks").descending()));

		assertThat(departmentStudents.getContent()).extracting(Student::getStudentName)
				.containsExactlyInAnyOrder("Ravi", "Ana");
		assertThat(highScorers.getContent()).extracting(Student::getStudentName)
				.containsExactlyInAnyOrder("Ravi", "Lee");
	}

	@Test
	void customDetailsQueryFetchesStudentRelationships() {
		Department department = departmentRepository.save(new Department("Engineering"));
		Course course = courseRepository.save(new Course("Databases"));
		Student student = student("Asha", 88.5, department);
		student.setAddress(new Address("10 Main Street", "Springfield", "12345"));
		student.getCourses().add(course);
		Student savedStudent = studentRepository.saveAndFlush(student);

		Student loadedStudent = studentRepository.findDetailsById(savedStudent.getStudentId())
				.orElseThrow();

		assertThat(loadedStudent.getAddress().getCity()).isEqualTo("Springfield");
		assertThat(loadedStudent.getDepartment().getDepartmentName()).isEqualTo("Engineering");
		assertThat(loadedStudent.getCourses()).extracting(Course::getCourseName)
				.containsExactly("Databases");
	}

	private Student student(String name, double marks, Department department) {
		Student student = new Student();
		student.setStudentName(name);
		student.setMarks(marks);
		student.setDepartment(department);
		return student;
	}
}
