package com.example.studentmanagement;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.TestExecutionListeners.MergeMode;
import org.springframework.test.context.event.ApplicationEventsTestExecutionListener;
import org.springframework.test.context.event.EventPublishingTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextBeforeModesTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import org.springframework.test.context.jdbc.SqlScriptsTestExecutionListener;
import org.springframework.test.context.web.ServletTestExecutionListener;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestExecutionListeners(
        listeners = {
                ServletTestExecutionListener.class,
                DirtiesContextBeforeModesTestExecutionListener.class,
                ApplicationEventsTestExecutionListener.class,
                DependencyInjectionTestExecutionListener.class,
                DirtiesContextTestExecutionListener.class,
                TransactionalTestExecutionListener.class,
                SqlScriptsTestExecutionListener.class,
                EventPublishingTestExecutionListener.class
        },
        mergeMode = MergeMode.REPLACE_DEFAULTS)
class StudentManagementApplicationTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private StudentRepository studentRepository;
    @Autowired private ObjectMapper objectMapper;

    @BeforeEach
    void clearStudents() {
        studentRepository.deleteAll();
    }

    @Test
    void createsAndReadsStudent() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Ananya Rao", "CSE", "ananya@example.com", 88)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").isNumber())
                .andExpect(jsonPath("$.studentName").value("Ananya Rao"));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("ananya@example.com"));
    }

    @Test
    void updatesAndDeletesStudent() throws Exception {
        Student saved = studentRepository.save(new Student("Ananya Rao", "CSE", "ananya@example.com", 88));

        mockMvc.perform(put("/students/{id}", saved.getStudentId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Ananya R", "ECE", "ananya@example.com", 91)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("ECE"))
                .andExpect(jsonPath("$.marks").value(91));

        mockMvc.perform(delete("/students/{id}", saved.getStudentId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/students/{id}", saved.getStudentId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateEmailWithoutCaseSensitivity() throws Exception {
        studentRepository.save(new Student("Ananya Rao", "CSE", "ananya@example.com", 88));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Another Student", "ECE", "ANANYA@example.com", 75)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("already exists")));
    }

    @Test
    void returnsFieldErrorsForInvalidStudent() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("", "CSE", "not-an-email", 101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.studentName").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.marks").exists());
    }

    @Test
    void returnsBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or malformed"));
    }

    @Test
    void returnsNotFoundForUnknownStudent() throws Exception {
        mockMvc.perform(get("/students/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/students/99999"));
    }

    private String studentJson(String name, String department, String email, Integer marks) throws Exception {
        return objectMapper.writeValueAsString(new Student(name, department, email, marks));
    }
}
