package com.example.day14.ai.evaluation;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class PromptEvaluator {
  private final AiEvaluationService evaluator;
  public PromptEvaluator(AiEvaluationService evaluator) { this.evaluator = evaluator; }
  public record PromptRequest(String promptVersion, String prompt, List<EvaluationTestCase> testCases) {}
  public record PromptTestResult(String promptVersion, int total, int passed, int failed,
                                 double averageScore, List<CaseResult> cases) {}
  public record CaseResult(String id, int score, String status, List<String> issues) {}
  public record ComparisonResult(PromptTestResult versionA, PromptTestResult versionB, String betterVersion,
                                 int scoreDifference) {}

  public PromptTestResult test(PromptRequest request) {
    List<CaseResult> cases = new ArrayList<>();
    int totalScore = 0;
    for (EvaluationTestCase testCase : request.testCases()) {
      AiEvaluationResponse result = evaluator.evaluate(new AiEvaluationRequest(
        testCase.prompt(), testCase.referenceAnswer(), testCase.actualResponse(), null));
      boolean pass = result.overallScore() >= testCase.minimumScore();
      cases.add(new CaseResult(testCase.id(), result.overallScore(), pass ? "PASS" : "FAIL", result.issues()));
      totalScore += result.overallScore();
    }
    int passed = (int) cases.stream().filter(c -> "PASS".equals(c.status())).count();
    return new PromptTestResult(request.promptVersion(), cases.size(), passed, cases.size() - passed,
      cases.isEmpty() ? 0 : (double) totalScore / cases.size(), cases);
  }
  public ComparisonResult compare(PromptRequest versionA, PromptRequest versionB) {
    PromptTestResult a = test(versionA);
    PromptTestResult b = test(versionB);
    int difference = (int) Math.round(a.averageScore() - b.averageScore());
    String better = difference == 0 ? "TIE" : (difference > 0 ? versionA.promptVersion() : versionB.promptVersion());
    return new ComparisonResult(a, b, better, Math.abs(difference));
  }
}
