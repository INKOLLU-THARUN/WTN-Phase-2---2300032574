package com.example.marksservice.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.marksservice.entity.Marks;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MarksControllerIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void createFetchUpdateDeleteAndFilterMarks() throws Exception {
        Marks marks = new Marks(null, 1L, 1L, "Java Programming", 85, 100);
        String body = mockMvc.perform(post("/marks").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(marks)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.subject").value("Java Programming"))
                .andReturn().getResponse().getContentAsString();
        Marks created = objectMapper.readValue(body, Marks.class);

        mockMvc.perform(get("/marks/{id}", created.getId())).andExpect(status().isOk());
        mockMvc.perform(get("/marks/student/1")).andExpect(status().isOk());
        mockMvc.perform(get("/marks/course/1")).andExpect(status().isOk());
        marks.setMarksObtained(90);
        mockMvc.perform(put("/marks/{id}", created.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(marks)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.marksObtained").value(90));
        mockMvc.perform(delete("/marks/{id}", created.getId())).andExpect(status().isNoContent());
    }

    @Test
    void invalidMarksAndMissingRecord() throws Exception {
        Marks invalid = new Marks(null, 1L, 1L, "Java", 101, 100);
        mockMvc.perform(post("/marks").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/marks/999999")).andExpect(status().isNotFound());
    }
}
