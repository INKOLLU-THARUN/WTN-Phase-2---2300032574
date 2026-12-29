package com.example.day14.ai.evaluation;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class PromptEvaluatorTest {
  @Test void comparesTwoVersions() {
    AiEvaluationService evaluator=new AiEvaluationService();
    PromptEvaluator prompts=new PromptEvaluator(evaluator);
    EvaluationTestCase test=new EvaluationTestCase("T1","test","Explain Java","Java is a language","Java supports classes and object-oriented programming.",50);
    PromptEvaluator.PromptRequest a=new PromptEvaluator.PromptRequest("v1","Explain Java",List.of(test));
    PromptEvaluator.PromptRequest b=new PromptEvaluator.PromptRequest("v2","Explain Java clearly",List.of(test));
    PromptEvaluator.ComparisonResult result=prompts.compare(a,b);
    assertNotNull(result.betterVersion());
  }
}
