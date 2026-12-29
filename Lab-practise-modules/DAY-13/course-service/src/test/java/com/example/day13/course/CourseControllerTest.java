package com.example.day13.course;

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
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crudAndValidation() throws Exception {
        String created = mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCourse())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseName").value("Spring Boot Fundamentals"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = (Number) objectMapper.readValue(created, Map.class).get("id");

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Backend"));

        mockMvc.perform(get("/courses/{id}", id.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.difficultyLevel").value("BEGINNER"));

        mockMvc.perform(put("/courses/{id}", id.longValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "courseName", "Spring Boot Services",
                                "description", "Build and test HTTP services.",
                                "duration", 30,
                                "instructor", "Ada Lovelace",
                                "category", "Backend",
                                "difficultyLevel", "INTERMEDIATE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.difficultyLevel").value("INTERMEDIATE"));

        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(delete("/courses/{id}", id.longValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/courses/{id}", id.longValue()))
                .andExpect(status().isNotFound());
    }

    private Map<String, Object> validCourse() {
        return Map.of(
                "courseName", "Spring Boot Fundamentals",
                "description", "Introduction to Spring Boot web services.",
                "duration", 24,
                "instructor", "Ada Lovelace",
                "category", "Backend",
                "difficultyLevel", "BEGINNER");
    }
}
