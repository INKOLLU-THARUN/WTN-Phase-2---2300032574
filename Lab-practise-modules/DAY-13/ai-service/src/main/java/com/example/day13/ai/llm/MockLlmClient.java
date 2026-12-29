package com.example.day13.ai.llm;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.mode", havingValue = "mock", matchIfMissing = true)
public class MockLlmClient implements LlmClient {
    @Override
    public String generate(String prompt) {
        return "[MOCK DEMO RESPONSE]\\nThis structured response was generated locally for demonstration; "
                + "no external LLM was contacted.";
    }
}
