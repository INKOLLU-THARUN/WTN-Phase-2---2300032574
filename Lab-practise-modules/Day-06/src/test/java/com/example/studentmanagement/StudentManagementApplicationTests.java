package com.example.studentmanagement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class StudentManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void openApiAndSwaggerUiShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Student Management System API"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"))
                .andExpect(jsonPath("$.paths['/students'].get").exists())
                .andExpect(jsonPath("$.paths['/students'].post").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/students/{id}'].delete").exists())
                .andExpect(jsonPath("$.components.schemas.Student").exists())
                .andExpect(jsonPath("$.components.schemas.ApiError").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void crudEndpointsShouldCreateRetrieveUpdateAndDeleteStudent() throws Exception {
        String email = "student-" + UUID.randomUUID() + "@example.com";
        MvcResult createResult = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Initial Student", email, 85)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Initial Student"))
                .andExpect(jsonPath("$.email").value(email))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());

        mockMvc.perform(get("/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        String updatedEmail = "updated-" + email;
        mockMvc.perform(put("/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Updated Student", updatedEmail, 92)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Updated Student"))
                .andExpect(jsonPath("$.email").value(updatedEmail))
                .andExpect(jsonPath("$.marks").value(92));

        mockMvc.perform(delete("/students/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/students/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidPayloadDuplicateEmailAndInvalidIdsShouldReturnDocumentedErrors() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"\",\"department\":\"CS\",\"email\":\"bad-email\",\"marks\":101}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());

        String email = "duplicate-" + UUID.randomUUID() + "@example.com";
        MvcResult createResult = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Duplicate Test", email, 70)))
                .andExpect(status().isCreated())
                .andReturn();
        long id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson("Duplicate Test", email, 70)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        mockMvc.perform(get("/students/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mockMvc.perform(get("/students/999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mockMvc.perform(delete("/students/{id}", id))
                .andExpect(status().isNoContent());
    }

    private String studentJson(String name, String email, int marks) {
        return "{\"studentName\":\"" + name
                + "\",\"department\":\"Computer Science\",\"email\":\"" + email
                + "\",\"marks\":" + marks + "}";
    }
}
