package com.example.studentmanagement.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Student existingStudent;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        existingStudent = studentRepository.save(
                new Student(null, "Ananya Rao", "Computer Science", "ananya@example.com", 91.0)
        );
    }

    @Test
    void createStudent_shouldReturn201Created() throws Exception {
        Student payload = new Student(null, "Karthik Iyer", "Mechanical", "karthik@example.com", 84.5);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName", is("Karthik Iyer")))
                .andExpect(jsonPath("$.department", is("Mechanical")))
                .andExpect(jsonPath("$.email", is("karthik@example.com")))
                .andExpect(jsonPath("$.marks", is(84.5)));
    }

    @Test
    void getAllStudents_shouldReturnList() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("ananya@example.com")));
    }

    @Test
    void getStudentById_shouldReturnStudent() throws Exception {
        mockMvc.perform(get("/students/{id}", existingStudent.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName", is("Ananya Rao")));
    }

    @Test
    void createStudent_withInvalidPayload_shouldReturn400BadRequest() throws Exception {
        Student invalid = new Student(null, "", "", "not-an-email", 150.0);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.details", hasSize(6)));
    }

    @Test
    void getStudentById_whenMissing_shouldReturn404NotFound() throws Exception {
        mockMvc.perform(get("/students/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void updateStudent_shouldReturn200Ok() throws Exception {
        Student updated = new Student(null, "Ananya Updated", "AI", "ananya@example.com", 96.0);

        mockMvc.perform(put("/students/{id}", existingStudent.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName", is("Ananya Updated")))
                .andExpect(jsonPath("$.marks", is(96.0)));
    }

    @Test
    void deleteStudent_shouldReturn204NoContent() throws Exception {
        mockMvc.perform(delete("/students/{id}", existingStudent.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void createStudent_withDuplicateEmail_shouldReturn409Conflict() throws Exception {
        Student duplicate = new Student(null, "Other Name", "ECE", "ananya@example.com", 79.0);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void createStudent_withEmailDifferentOnlyByCase_shouldReturn409Conflict() throws Exception {
        Student duplicate = new Student(null, "Other Name", "ECE", "ANANYA@EXAMPLE.COM", 79.0);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void updateStudent_whenMissing_shouldReturn404NotFound() throws Exception {
        Student updated = new Student(null, "Missing Student", "AI", "missing@example.com", 85.0);

        mockMvc.perform(put("/students/{id}", 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void deleteStudent_whenMissing_shouldReturn404NotFound() throws Exception {
        mockMvc.perform(delete("/students/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
