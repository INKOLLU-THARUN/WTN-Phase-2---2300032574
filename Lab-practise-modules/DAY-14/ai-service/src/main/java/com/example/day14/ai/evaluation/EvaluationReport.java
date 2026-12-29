package com.example.day14.ai.evaluation;
import java.time.Instant;
import java.util.List;
import java.util.Map;
public record EvaluationReport(
  String reportId, int totalCases, int passedCases, int failedCases,
  double averageQualityScore, Map<String, Double> metricAverages,
  List<FailedCase> failedCasesDetails, Instant timestamp, long executionTimeMs
) {
  public record FailedCase(String id, String prompt, int score, List<String> issues) {}
}
