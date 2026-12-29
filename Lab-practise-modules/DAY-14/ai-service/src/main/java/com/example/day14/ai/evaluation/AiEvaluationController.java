package com.example.day14.ai.evaluation;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AiEvaluationController {
  private final AiEvaluationService evaluator;
  private final PromptEvaluator promptEvaluator;
  private final EvaluationDataset dataset;
  private final PerformanceMetrics performance;

  public AiEvaluationController(AiEvaluationService evaluator, PromptEvaluator promptEvaluator,
                                EvaluationDataset dataset, PerformanceMetrics performance) {
    this.evaluator=evaluator; this.promptEvaluator=promptEvaluator; this.dataset=dataset; this.performance=performance;
  }

  @PostMapping("/evaluate")
  public AiEvaluationResponse evaluate(@Valid @RequestBody AiEvaluationRequest request) {
    long started=System.nanoTime();
    AiEvaluationResponse response=evaluator.evaluate(request);
    performance.record(true,(System.nanoTime()-started)/1_000_000,false);
    return response;
  }
  @PostMapping("/evaluation/prompts/test")
  public PromptEvaluator.PromptTestResult testPrompt(@RequestBody PromptEvaluator.PromptRequest request) {
    return promptEvaluator.test(request);
  }
  @PostMapping("/evaluation/prompts/compare")
  public PromptEvaluator.ComparisonResult comparePrompts(@RequestBody Map<String,PromptEvaluator.PromptRequest> request) {
    return promptEvaluator.compare(request.get("versionA"), request.get("versionB"));
  }
  @PostMapping("/evaluation/run")
  public EvaluationReport runEvaluation() {
    long started=System.nanoTime();
    List<EvaluationTestCase> cases=dataset.load();
    List<EvaluationReport.FailedCase> failed=new ArrayList<>();
    Map<String,List<Integer>> metricValues=new LinkedHashMap<>();
    int passed=0; double total=0;
    for(EvaluationTestCase testCase:cases) {
      AiEvaluationResponse result=evaluator.evaluate(new AiEvaluationRequest(testCase.prompt(),testCase.referenceAnswer(),testCase.actualResponse(),null));
      total += result.overallScore();
      for(EvaluationMetric metric:result.metrics()) metricValues.computeIfAbsent(metric.name(),k->new ArrayList<>()).add(metric.score());
      if(result.overallScore()>=testCase.minimumScore()) passed++;
      else failed.add(new EvaluationReport.FailedCase(testCase.id(),testCase.prompt(),result.overallScore(),result.issues()));
    }
    Map<String,Double> averages=new LinkedHashMap<>();
    metricValues.forEach((name,values)->averages.put(name,values.stream().mapToInt(i->i).average().orElse(0)));
    long elapsed=(System.nanoTime()-started)/1_000_000;
    performance.record(true,elapsed,false);
    return new EvaluationReport(UUID.randomUUID().toString(),cases.size(),passed,cases.size()-passed,
      cases.isEmpty()?0:total/cases.size(),averages,failed,Instant.now(),elapsed);
  }
  @GetMapping("/evaluation/performance")
  public Map<String,Object> performance() { return performance.snapshot(); }
  @GetMapping("/evaluation/history")
  public Collection<AiEvaluationResponse> history() { return evaluator.history(); }
  @GetMapping("/evaluation/history/{id}")
  public AiEvaluationResponse historyItem(@PathVariable String id) {
    return evaluator.history(id).orElseThrow(() -> new NoSuchElementException("Evaluation history item not found: "+id));
  }
  @PostMapping("/generate")
  public Map<String,Object> generate(@RequestBody Map<String,String> request) {
    String prompt=request.getOrDefault("prompt","").trim();
    if(prompt.isBlank()) throw new IllegalArgumentException("prompt must not be blank");
    return Map.of("providerMode","MOCK_DETERMINISTIC","response","Mock answer for: "+prompt,"model","mock");
  }
}
