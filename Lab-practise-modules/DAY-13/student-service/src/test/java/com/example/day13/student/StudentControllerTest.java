package com.example.day13.student;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crudAndValidation() throws Exception {
        String created = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validStudent("rahul@example.com"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.marks").value(85))
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = (Number) objectMapper.readValue(created, Map.class).get("id");

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("rahul@example.com"));

        mockMvc.perform(get("/students/{id}", id.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Computer Science"));

        mockMvc.perform(put("/students/{id}", id.longValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Rahul Sharma",
                                "email", "rahul@example.com",
                                "department", "Computer Science",
                                "age", 21,
                                "marks", 90,
                                "skills", java.util.List.of("Java", "SQL")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(90));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "",
                                "email", "not-an-email",
                                "department", "Computer Science",
                                "age", 10,
                                "marks", 150,
                                "skills", java.util.List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/students/{id}", 99999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(delete("/students/{id}", id.longValue()))
                .andExpect(status().isNoContent());
    }

    private Map<String, Object> validStudent(String email) {
        return Map.of(
                "name", "Rahul",
                "email", email,
                "department", "Computer Science",
                "age", 20,
                "marks", 85,
                "skills", java.util.List.of("Java", "Spring Boot", "SQL"));
    }
}
