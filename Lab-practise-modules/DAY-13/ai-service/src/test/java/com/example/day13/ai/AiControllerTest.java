package com.example.day13.ai;

import com.example.day13.ai.client.StudentCourseClient;
import com.example.day13.ai.config.AiProperties;
import com.example.day13.ai.controller.AiController;
import com.example.day13.ai.exception.GlobalExceptionHandler;
import com.example.day13.ai.llm.LlmClient;
import com.example.day13.ai.prompt.PromptTemplates;
import com.example.day13.ai.service.GenerativeAiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

class AiControllerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LlmClient llmClient = prompt -> "[MOCK DEMO RESPONSE]";
        AiProperties properties = new AiProperties();
        properties.getAi().setMode("mock");
        PromptTemplates prompts = new PromptTemplates();
        StudentCourseClient downstream = mock(StudentCourseClient.class);
        GenerativeAiService service = new GenerativeAiService(llmClient, prompts, properties, downstream);
        mockMvc = MockMvcBuilders.standaloneSetup(new AiController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void allFiveMockEndpointsWork() throws Exception {
        postMock("/ai/student-summary",
                "{\"name\":\"Rahul\",\"department\":\"Computer Science\",\"marks\":85,\"skills\":[\"Java\"]}",
                "student-summary");
        postMock("/ai/course-recommendation",
                "{\"interests\":[\"Java\"],\"goal\":\"Backend developer\",\"availableCourses\":[\"Spring Boot Fundamentals\"]}",
                "course-recommendation");
        postMock("/ai/learning-roadmap",
                "{\"goal\":\"Become a Java developer\",\"currentLevel\":\"Beginner\",\"weeks\":8}",
                "learning-roadmap");
        postMock("/ai/performance-feedback",
                "{\"studentName\":\"Rahul\",\"marks\":72,\"attendance\":88}",
                "performance-feedback");
        postMock("/ai/course-description",
                "{\"courseName\":\"Spring Boot\",\"category\":\"Backend\",\"audience\":\"Developers\",\"durationHours\":24}",
                "course-description");
    }

    @Test
    void validationIsRejected() throws Exception {
        mockMvc.perform(post("/ai/learning-roadmap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private void postMock(String path, String body, String feature) throws Exception {
        mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feature").value(feature))
                .andExpect(jsonPath("$.mode").value("mock"))
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.containsString("MOCK DEMO")));
    }
}
