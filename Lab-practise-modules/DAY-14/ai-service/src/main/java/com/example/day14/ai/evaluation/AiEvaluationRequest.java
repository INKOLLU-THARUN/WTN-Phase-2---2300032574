package com.example.day14.ai.evaluation;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
public record AiEvaluationRequest(
  @NotBlank String prompt,
  String referenceAnswer,
  @NotBlank String actualResponse,
  List<String> criteria
) {}
