package com.wtn.day_3.dto;

import java.util.List;

import com.wtn.day_3.model.Student;

public record StudentResponse(
		Long studentId,
		String studentName,
		String email,
		double marks,
		AddressResponse address,
		DepartmentSummary department,
		List<CourseSummary> courses) {

	public static StudentResponse from(Student student) {
		AddressResponse address = student.getAddress() == null ? null : new AddressResponse(
				student.getAddress().getAddressId(),
				student.getAddress().getStreet(),
				student.getAddress().getCity(),
				student.getAddress().getPostalCode());
		DepartmentSummary department = new DepartmentSummary(
				student.getDepartment().getDepartmentId(),
				student.getDepartment().getDepartmentName());
		List<CourseSummary> courses = student.getCourses().stream()
				.map(course -> new CourseSummary(course.getCourseId(), course.getCourseName()))
				.toList();
		return new StudentResponse(
				student.getStudentId(),
				student.getStudentName(),
				student.getEmail(),
				student.getMarks(),
				address,
				department,
				courses);
	}

	public record AddressResponse(Long addressId, String street, String city, String postalCode) {
	}

	public record DepartmentSummary(Long departmentId, String departmentName) {
	}

	public record CourseSummary(Long courseId, String courseName) {
	}
}
