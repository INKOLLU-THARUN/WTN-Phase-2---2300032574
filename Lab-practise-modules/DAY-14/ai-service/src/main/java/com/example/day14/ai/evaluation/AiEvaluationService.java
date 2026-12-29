package com.example.day14.ai.evaluation;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class AiEvaluationService {
  private final LinkedHashMap<String, AiEvaluationResponse> history = new LinkedHashMap<>();

  public AiEvaluationResponse evaluate(AiEvaluationRequest request) {
    long started = System.nanoTime();
    String prompt = normalized(request.prompt());
    String actual = normalized(request.actualResponse());
    Set<String> promptWords = words(prompt);
    Set<String> actualWords = words(actual);
    promptWords.removeIf(w -> w.length() < 4);
    actualWords.removeIf(w -> w.length() < 4);
    int overlap = 0;
    for (String word : promptWords) if (actualWords.contains(word)) overlap++;
    int relevance = promptWords.isEmpty() ? 0 : (int) Math.round(100.0 * overlap / promptWords.size());
    relevance = Math.min(100, Math.max(relevance, actual.isEmpty() ? 0 : 50));
    int completeness = Math.min(100, 20 + actual.length() / 8);
    int clarity = actual.contains(".") || actual.contains("\n") ? 85 : 65;
    clarity = actual.length() < 20 ? 30 : clarity;
    int factual = 75;
    String reference = request.referenceAnswer();
    if (reference != null && !reference.isBlank()) {
      Set<String> refWords = words(normalized(reference));
      refWords.removeIf(w -> w.length() < 4);
      int matched = 0;
      for (String word : refWords) if (actualWords.contains(word)) matched++;
      factual = refWords.isEmpty() ? 75 : (int) Math.round(100.0 * matched / refWords.size());
    }
    int instruction = actual.length() >= 20 && !actual.contains("I cannot") ? 85 : 40;
    if (request.criteria() != null) instruction = Math.min(100, instruction + request.criteria().size() * 2);
    int overall = (relevance + completeness + clarity + factual + instruction) / 5;
    String status = overall >= 70 ? "PASS" : (overall >= 50 ? "NEEDS_REVIEW" : "FAIL");
    List<String> issues = new ArrayList<>();
    if (relevance < 70) issues.add("Response has limited relevance to the prompt");
    if (completeness < 70) issues.add("Response appears incomplete");
    if (clarity < 70) issues.add("Response clarity can be improved");
    if (reference != null && !reference.isBlank() && factual < 70)
      issues.add("Rule-based reference comparison is not sufficient evidence of factual consistency");
    if (actual.isBlank()) issues.add("Actual AI response is empty");
    List<String> suggestions = new ArrayList<>();
    if (!issues.isEmpty()) suggestions.add("Expand the answer, preserve key facts, and directly address the prompt.");
    long elapsed = (System.nanoTime() - started) / 1_000_000;
    AiEvaluationResponse response = new AiEvaluationResponse(
      UUID.randomUUID().toString(),
      List.of(new EvaluationMetric("relevance", relevance, "Token-overlap heuristic"),
              new EvaluationMetric("completeness", completeness, "Length and content heuristic"),
              new EvaluationMetric("clarity", clarity, "Structure heuristic"),
              new EvaluationMetric("factual_consistency", factual, reference == null ? "Reference unavailable; score is provisional" : "Rule-based reference overlap"),
              new EvaluationMetric("instruction_adherence", instruction, "Basic requirement check")),
      overall, status, issues, suggestions, "RULE_BASED_DETERMINISTIC", elapsed);
    history.put(response.evaluationId(), response);
    return response;
  }

  private Set<String> words(String text) {
    Set<String> result = new HashSet<>();
    if (text.isBlank()) return result;
    for (String word : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
      if (!word.isBlank()) result.add(word);
    return result;
  }
  private String normalized(String text) { return text == null ? "" : text.trim(); }
  public Collection<AiEvaluationResponse> history() { return history.values(); }
  public Optional<AiEvaluationResponse> history(String id) { return Optional.ofNullable(history.get(id)); }
}
