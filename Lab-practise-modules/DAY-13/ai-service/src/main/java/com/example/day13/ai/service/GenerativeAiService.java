package com.example.day13.ai.service;

import com.example.day13.ai.client.StudentCourseClient;
import com.example.day13.ai.config.AiProperties;
import com.example.day13.ai.dto.*;
import com.example.day13.ai.llm.LlmClient;
import com.example.day13.ai.prompt.PromptTemplates;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GenerativeAiService {
    private final LlmClient llmClient;
    private final PromptTemplates prompts;
    private final AiProperties properties;
    private final StudentCourseClient studentCourseClient;

    public GenerativeAiService(LlmClient llmClient, PromptTemplates prompts,
                               AiProperties properties, StudentCourseClient studentCourseClient) {
        this.llmClient = llmClient;
        this.prompts = prompts;
        this.properties = properties;
        this.studentCourseClient = studentCourseClient;
    }

    public AiResponse studentSummary(StudentSummaryRequest request) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("name", request.name());
        values.put("department", value(request.department()));
        values.put("marks", value(request.marks()));
        values.put("skills", String.join(", ", request.skills()));
        return generate("student-summary", values);
    }

    public AiResponse courseRecommendation(CourseRecommendationRequest request) {
        Map<String, String> values = new LinkedHashMap<>();
        String studentDetails = "Not supplied";
        if (request.studentId() != null) {
            studentDetails = studentCourseClient.getStudent(request.studentId()).toString();
        }
        List<String> courses = request.availableCourses();
        if (courses == null || courses.isEmpty()) {
            courses = studentCourseClient.getAvailableCourses();
        }
        values.put("student", studentDetails);
        values.put("interests", String.join(", ", request.interests()));
        values.put("goal", request.goal());
        values.put("courses", courses.isEmpty() ? "No available courses found" : String.join(", ", courses));
        return generate("course-recommendation", values);
    }

    public AiResponse learningRoadmap(LearningRoadmapRequest request) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("goal", request.goal());
        values.put("currentLevel", value(request.currentLevel()));
        values.put("weeks", value(request.weeks()));
        return generate("learning-roadmap", values);
    }

    public AiResponse performanceFeedback(PerformanceFeedbackRequest request) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("studentName", request.studentName());
        values.put("marks", value(request.marks()));
        values.put("attendance", value(request.attendance()));
        values.put("subjectNotes", value(request.subjectNotes()));
        return generate("performance-feedback", values);
    }

    public AiResponse courseDescription(CourseDescriptionRequest request) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("courseName", request.courseName());
        values.put("category", value(request.category()));
        values.put("audience", value(request.audience()));
        values.put("duration", value(request.durationHours()));
        values.put("difficulty", value(request.difficultyLevel()));
        return generate("course-description", values);
    }

    private AiResponse generate(String feature, Map<String, String> values) {
        String prompt = prompts.render(feature, values);
        String mode = properties.getAi().getMode();
        return new AiResponse(feature, mode, llmClient.generate(prompt));
    }

    private String value(Object value) {
        return value == null ? "Not specified" : String.valueOf(value);
    }
}
