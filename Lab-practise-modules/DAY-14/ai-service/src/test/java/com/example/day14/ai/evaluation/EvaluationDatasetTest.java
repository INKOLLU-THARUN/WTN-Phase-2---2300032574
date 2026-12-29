package com.example.day14.ai.evaluation;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class EvaluationDatasetTest {
  @Test void datasetHasAtLeastFifteenCases() {
    AiEvaluationService evaluator=new AiEvaluationService();
    EvaluationDataset dataset=new EvaluationDataset(new com.fasterxml.jackson.databind.ObjectMapper());
    assertTrue(dataset.load().size()>=15);
  }
}
