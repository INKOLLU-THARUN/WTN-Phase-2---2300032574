package com.example.day13.enrollment;

import com.example.day13.enrollment.client.ServiceLookupClient;
import com.example.day13.enrollment.exception.ApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EnrollmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ServiceLookupClient lookupClient;

    @Test
    void createsReadsAndDeletesWhenStudentAndCourseExist() throws Exception {
        when(lookupClient.studentExists(1L)).thenReturn(true);
        when(lookupClient.courseExists(2L)).thenReturn(true);

        String created = mockMvc.perform(post("/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", 1, "courseId", 2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andExpect(jsonPath("$.studentId").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = (Number) objectMapper.readValue(created, Map.class).get("id");

        mockMvc.perform(get("/enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(2));

        mockMvc.perform(get("/enrollments/{id}", id.longValue()))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/enrollments/{id}", id.longValue()))
                .andExpect(status().isNoContent());
    }

    @Test
    void missingStudentIsNotFound() throws Exception {
        when(lookupClient.studentExists(9L)).thenReturn(false);
        mockMvc.perform(post("/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", 9, "courseId", 2))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STUDENT_NOT_FOUND"));
    }

    @Test
    void downstreamOutageIsServiceUnavailable() throws Exception {
        when(lookupClient.studentExists(1L)).thenThrow(new ApiException(
                HttpStatus.SERVICE_UNAVAILABLE, "DOWNSTREAM_UNAVAILABLE", "Student service is unavailable."));
        mockMvc.perform(post("/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", 1, "courseId", 2))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("DOWNSTREAM_UNAVAILABLE"));
    }

    @Test
    void invalidBodyIsRejected() throws Exception {
        mockMvc.perform(post("/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
