package com.wtn.day_3.dto;

import java.util.List;

public record CreateStudentRequest(
		String studentName,
		String email,
		double marks,
		Long departmentId,
		AddressRequest address,
		List<Long> courseIds) {

	public record AddressRequest(String street, String city, String postalCode) {
	}
}
