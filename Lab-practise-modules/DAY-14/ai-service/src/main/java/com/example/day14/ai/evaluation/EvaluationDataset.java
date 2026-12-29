package com.example.day14.ai.evaluation;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class EvaluationDataset {
  private final ObjectMapper mapper;
  public EvaluationDataset(ObjectMapper mapper) { this.mapper = mapper; }
  public List<EvaluationTestCase> load() {
    try (InputStream input = getClass().getResourceAsStream("/evaluation-dataset.json")) {
      if (input == null) throw new IllegalStateException("Evaluation dataset is missing");
      return mapper.readValue(input, new TypeReference<List<EvaluationTestCase>>() {});
    } catch (IOException e) { throw new IllegalStateException("Unable to load evaluation dataset", e); }
  }
}
