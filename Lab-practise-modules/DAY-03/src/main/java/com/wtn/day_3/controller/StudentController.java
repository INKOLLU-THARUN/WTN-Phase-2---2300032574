package com.wtn.day_3.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.wtn.day_3.dto.CreateStudentRequest;
import com.wtn.day_3.dto.StudentResponse;
import com.wtn.day_3.model.Address;
import com.wtn.day_3.model.Course;
import com.wtn.day_3.model.Department;
import com.wtn.day_3.model.Student;
import com.wtn.day_3.repository.CourseRepository;
import com.wtn.day_3.repository.DepartmentRepository;
import com.wtn.day_3.repository.StudentRepository;

@RestController
@RequestMapping("/students")
public class StudentController {

	private final StudentRepository studentRepository;
	private final DepartmentRepository departmentRepository;
	private final CourseRepository courseRepository;

	public StudentController(
			StudentRepository studentRepository,
			DepartmentRepository departmentRepository,
			CourseRepository courseRepository) {
		this.studentRepository = studentRepository;
		this.departmentRepository = departmentRepository;
		this.courseRepository = courseRepository;
	}

	@GetMapping
	@Transactional(readOnly = true)
	public Page<StudentResponse> getStudents(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {
		return studentRepository.findAll(createPageable(page, size, sortBy, direction))
				.map(StudentResponse::from);
	}

	@GetMapping("/sort/name")
	@Transactional(readOnly = true)
	public List<StudentResponse> sortByName() {
		return studentRepository.findAllByOrderByStudentNameAsc().stream()
				.map(StudentResponse::from).toList();
	}

	@GetMapping("/sort/marks")
	@Transactional(readOnly = true)
	public List<StudentResponse> sortByMarks() {
		return studentRepository.findAllByOrderByMarksDesc().stream()
				.map(StudentResponse::from).toList();
	}

	@GetMapping("/department/{departmentId}")
	@Transactional(readOnly = true)
	public Page<StudentResponse> getStudentsByDepartment(
			@PathVariable Long departmentId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {
		if (!departmentRepository.existsById(departmentId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found");
		}
		return studentRepository.findByDepartmentId(
				departmentId, createPageable(page, size, sortBy, direction))
				.map(StudentResponse::from);
	}

	@GetMapping("/search/marks")
	@Transactional(readOnly = true)
	public Page<StudentResponse> getStudentsByMinimumMarks(
			@RequestParam double minimum,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return studentRepository.findByMinimumMarks(minimum, createPageable(page, size, "marks", "desc"))
				.map(StudentResponse::from);
	}

	@PostMapping
	@org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
	@Transactional
	public StudentResponse createStudent(@RequestBody CreateStudentRequest request) {
		Department department = departmentRepository.findById(request.departmentId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));

		Student student = new Student();
		student.setStudentName(request.studentName());
		student.setEmail(request.email());
		student.setMarks(request.marks());
		student.setDepartment(department);

		if (request.address() != null) {
			student.setAddress(new Address(
					request.address().street(),
					request.address().city(),
					request.address().postalCode()));
		}

		List<Long> courseIds = request.courseIds() == null ? List.of() : request.courseIds();
		Set<Course> courses = courseIds.stream()
				.map(courseId -> courseRepository.findById(courseId)
						.orElseThrow(() -> new ResponseStatusException(
								HttpStatus.NOT_FOUND, "Course not found: " + courseId)))
				.collect(Collectors.toSet());
		student.setCourses(courses);
		return StudentResponse.from(studentRepository.save(student));
	}

	@GetMapping("/{studentId}/details")
	@Transactional(readOnly = true)
	public StudentResponse getStudentDetails(@PathVariable Long studentId) {
		Student student = studentRepository.findDetailsById(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
		return StudentResponse.from(student);
	}

	private Pageable createPageable(int page, int size, String sortBy, String direction) {
		if (page < 0 || size < 1 || size > 100) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be between 1 and 100");
		}

		String property = switch (sortBy.toLowerCase()) {
			case "name" -> "studentName";
			case "marks" -> "marks";
			case "id" -> "studentId";
			default -> throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "sortBy must be name, marks, or id");
		};

		Sort.Direction sortDirection = switch (direction.toLowerCase()) {
			case "asc" -> Sort.Direction.ASC;
			case "desc" -> Sort.Direction.DESC;
			default -> throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "direction must be asc or desc");
		};
		return PageRequest.of(page, size, Sort.by(sortDirection, property));
	}
}
