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
import com.wtn.day_3.model.Department;
import com.wtn.day_3.repository.DepartmentRepository;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

	private final DepartmentRepository departmentRepository;

	public DepartmentController(DepartmentRepository departmentRepository) {
		this.departmentRepository = departmentRepository;
	}

	@GetMapping
	public List<Department> getDepartments() {
		return departmentRepository.findAll();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Department createDepartment(@RequestBody NamedEntityRequest request) {
		return departmentRepository.save(new Department(request.name()));
	}
}
