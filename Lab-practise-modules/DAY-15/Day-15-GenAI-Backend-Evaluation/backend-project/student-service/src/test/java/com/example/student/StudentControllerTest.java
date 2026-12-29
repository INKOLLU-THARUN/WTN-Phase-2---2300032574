package com.example.student;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean StudentService service;

    @Test void createStudentSuccessfully() throws Exception {
        Student student = new Student("Asha", "asha@example.com", "CSE");
        student.setId(1L);
        when(service.create(any(Student.class))).thenReturn(student);
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Student("Asha", "asha@example.com", "CSE"))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("asha@example.com"));
    }

    @Test void rejectInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"bad-email\",\"department\":\"CSE\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        verify(service, never()).create(any());
    }

    @Test void rejectEmptyName() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"asha@example.com\",\"department\":\"CSE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test void rejectMissingFields() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"department\":\"CSE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test void rejectMalformedJson() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{bad"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Invalid JSON request body"));
    }

    @Test void retrieveByIdSuccessfully() throws Exception {
        Student student = new Student("Ravi", "ravi@example.com", "ECE");
        student.setId(2L);
        when(service.getById(2L)).thenReturn(student);
        mockMvc.perform(get("/api/students/2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi"));
    }

    @Test void retrieveMissingStudent() throws Exception {
        when(service.getById(99L)).thenThrow(new StudentNotFoundException(99L));
        mockMvc.perform(get("/api/students/99")).andExpect(status().isNotFound());
    }

    @Test void retrieveAllStudents() throws Exception {
        when(service.getAll()).thenReturn(List.of(new Student("Asha", "asha@example.com", "CSE")));
        mockMvc.perform(get("/api/students")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asha"));
    }

    @Test void updateStudentSuccessfully() throws Exception {
        Student student = new Student("New", "new@example.com", "ECE");
        student.setId(1L);
        when(service.update(eq(1L), any(Student.class))).thenReturn(student);
        mockMvc.perform(put("/api/students/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New\",\"email\":\"new@example.com\",\"department\":\"ECE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("New"));
    }

    @Test void deleteStudentSuccessfully() throws Exception {
        doNothing().when(service).delete(1L);
        mockMvc.perform(delete("/api/students/1")).andExpect(status().isNoContent());
        verify(service).delete(1L);
    }

    @Test void duplicateEmailRejected() throws Exception {
        doThrow(new org.springframework.dao.DataIntegrityViolationException("Email already exists"))
                .when(service).create(any(Student.class));
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"asha@example.com\",\"department\":\"CSE\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Email already exists"));
    }

    @Test void searchByName() throws Exception {
        when(service.searchByName("Ash")).thenReturn(List.of(new Student("Asha", "asha@example.com", "CSE")));
        mockMvc.perform(get("/api/students").param("name", "Ash"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Asha"));
    }
}
