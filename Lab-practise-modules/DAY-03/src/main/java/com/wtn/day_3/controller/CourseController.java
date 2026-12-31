package com.wtn.day_3.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wtn.day_3.dto.NamedEntityRequest;
import com.wtn.day_3.model.Course;
import com.wtn.day_3.repository.CourseRepository;

@RestController
@RequestMapping("/courses")
public class CourseController {

	private final CourseRepository courseRepository;

	public CourseController(CourseRepository courseRepository) {
		this.courseRepository = courseRepository;
	}

	@GetMapping
	public List<Course> getCourses() {
		return courseRepository.findAll();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Course createCourse(@RequestBody NamedEntityRequest request) {
		return courseRepository.save(new Course(request.name()));
	}
}
