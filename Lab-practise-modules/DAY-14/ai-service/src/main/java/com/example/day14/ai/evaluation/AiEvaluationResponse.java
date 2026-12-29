package com.example.day14.ai.evaluation;
import java.util.List;
public record AiEvaluationResponse(
  String evaluationId, List<EvaluationMetric> metrics, int overallScore,
  String status, List<String> issues, List<String> suggestions,
  String evaluationMode, long executionTimeMs
) {}
