package com.example.day14.ai.evaluation;
public record EvaluationTestCase(
  String id, String category, String prompt, String referenceAnswer,
  String actualResponse, int minimumScore
) {}
