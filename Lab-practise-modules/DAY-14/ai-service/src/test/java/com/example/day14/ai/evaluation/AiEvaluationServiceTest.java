package com.example.day14.ai.evaluation;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class AiEvaluationServiceTest {
  private final AiEvaluationService service=new AiEvaluationService();
  @Test void scoresRelevantCompleteResponse() {
    AiEvaluationResponse response=service.evaluate(new AiEvaluationRequest(
      "Summarize Riya performance","Riya is strong in Mathematics.","Riya performs strongly in Mathematics and needs to improve Writing.",null));
    assertTrue(response.overallScore()>0);
    assertEquals("RULE_BASED_DETERMINISTIC",response.evaluationMode());
  }
  @Test void rejectsEmptyResponse() {
    AiEvaluationResponse response=service.evaluate(new AiEvaluationRequest("Describe Python","Python is a programming language","",null));
    assertTrue(response.status().equals("FAIL") || response.status().equals("NEEDS_REVIEW"));
  }
  @Test void storesHistory() {
    AiEvaluationResponse response=service.evaluate(new AiEvaluationRequest("question","answer","A detailed answer.",null));
    assertTrue(service.history(response.evaluationId()).isPresent());
  }
}
