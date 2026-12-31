package com.example.studentmanagement.controller;

import com.example.studentmanagement.dto.ApiError;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

@RestController
@RequestMapping("/students")
@Tag(name = "Student Management", description = "CRUD operations for managing student records")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(
            summary = "Get all students",
            description = "Retrieves a list of all student records stored in the database."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved list of students",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Student.class)),
                            examples = @ExampleObject(
                                    name = "Student List Example",
                                    value = "[{\"id\":1,\"studentName\":\"Aarav Sharma\",\"department\":\"Computer Science\",\"email\":\"aarav.sharma@example.com\",\"marks\":88.5}]"
                            )
                    )
            )
    })
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get student by ID",
            description = "Retrieves a single student record using the provided unique student ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student found and returned successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Student.class),
                            examples = @ExampleObject(
                                    name = "Student Example",
                                    value = "{\"id\":1,\"studentName\":\"Aarav Sharma\",\"department\":\"Computer Science\",\"email\":\"aarav.sharma@example.com\",\"marks\":88.5}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found with the specified ID",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(
                                    name = "Not Found Example",
                                    value = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Student not found with id: 99\",\"timestamp\":\"2026-12-27T19:15:00\",\"details\":[]}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The student ID is not a valid number",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            )
    })
    public ResponseEntity<Student> getStudentById(
            @Parameter(description = "Unique ID of the student to retrieve", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PostMapping
    @Operation(
            summary = "Create a new student",
            description = "Validates and creates a new student record. Email must be unique."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Student object to create",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Student.class),
                    examples = @ExampleObject(
                            name = "Create Student Example",
                            value = "{\"studentName\":\"Rahul Sharma\",\"department\":\"Computer Science\",\"email\":\"rahul@gmail.com\",\"marks\":85}"
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Student created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Student.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error in request payload",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A student with the same email already exists",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            )
    })
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student created = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing student",
            description = "Updates the details of an existing student identified by ID."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Updated student details",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Student.class),
                    examples = @ExampleObject(
                            name = "Update Student Example",
                            value = "{\"studentName\":\"Rahul Sharma\",\"department\":\"Computer Science\",\"email\":\"rahul@gmail.com\",\"marks\":85}"
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Student.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error in request payload",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found with the specified ID",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Updated email is already assigned to another student",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The student ID is not a valid number or the request body is invalid",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            )
    })
    public ResponseEntity<Student> updateStudent(
            @Parameter(description = "Unique ID of the student to update", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a student",
            description = "Deletes the student record matching the provided ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Student deleted successfully"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found with the specified ID",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The student ID is not a valid number",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            )
    })
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Unique ID of the student to delete", example = "1", required = true)
            @PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
