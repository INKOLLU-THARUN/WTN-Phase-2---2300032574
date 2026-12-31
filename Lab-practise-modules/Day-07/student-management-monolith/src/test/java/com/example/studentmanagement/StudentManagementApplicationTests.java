package com.example.studentmanagement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:studentdb-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class StudentManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void clearStudents() {
        studentRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void shouldCreateAndListStudent() throws Exception {
        Student student = new Student(null, "Meera Nair", "Computer Science", "meera@example.com", 90.0);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("meera@example.com"));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetUpdateAndDeleteStudent() throws Exception {
        Student created = studentRepository.save(
                new Student(null, "Arjun Rao", "Information Technology", "arjun@example.com", 82.0));

        mockMvc.perform(get("/students/{id}", created.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Arjun Rao"));

        Student updated = new Student(null, "Arjun Rao", "Computer Science", "arjun@example.com", 91.0);
        mockMvc.perform(put("/students/{id}", created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Computer Science"))
                .andExpect(jsonPath("$.marks").value(91.0));

        mockMvc.perform(delete("/students/{id}", created.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/students/{id}", created.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidStudent() throws Exception {
        Student invalid = new Student(null, "", "", "not-an-email", 101.0);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        Student existing = new Student(null, "Meera Nair", "Computer Science", "duplicate@example.com", 90.0);
        studentRepository.save(existing);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new Student(null, "Another Student", "Science", "duplicate@example.com", 75.0))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }
}
