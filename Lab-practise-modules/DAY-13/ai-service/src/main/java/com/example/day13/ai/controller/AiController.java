package com.example.day13.ai.controller;

import com.example.day13.ai.dto.*;
import com.example.day13.ai.service.GenerativeAiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {
    private final GenerativeAiService service;

    public AiController(GenerativeAiService service) {
        this.service = service;
    }

    @PostMapping("/student-summary")
    public AiResponse studentSummary(@Valid @RequestBody StudentSummaryRequest request) {
        return service.studentSummary(request);
    }

    @PostMapping("/course-recommendation")
    public AiResponse courseRecommendation(@Valid @RequestBody CourseRecommendationRequest request) {
        return service.courseRecommendation(request);
    }

    @PostMapping("/learning-roadmap")
    public AiResponse learningRoadmap(@Valid @RequestBody LearningRoadmapRequest request) {
        return service.learningRoadmap(request);
    }

    @PostMapping("/performance-feedback")
    public AiResponse performanceFeedback(@Valid @RequestBody PerformanceFeedbackRequest request) {
        return service.performanceFeedback(request);
    }

    @PostMapping("/course-description")
    public AiResponse courseDescription(@Valid @RequestBody CourseDescriptionRequest request) {
        return service.courseDescription(request);
    }
}
