package com.example.day13.ai.prompt;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class PromptTemplates {
    public String render(String templateName, Map<String, String> variables) {
        try {
            String template = new String(
                    new ClassPathResource("prompts/" + templateName + ".txt").getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);
            for (Map.Entry<String, String> variable : variables.entrySet()) {
                template = template.replace("{{" + variable.getKey() + "}}",
                        variable.getValue() == null ? "" : variable.getValue());
            }
            return template;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load prompt template: " + templateName, ex);
        }
    }
}
