package com.example.day13.ai.llm;

import com.example.day13.ai.exception.ApiException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.mode", havingValue = "real")
public class RealLlmClient implements LlmClient {
    private final ChatClient.Builder chatClientBuilder;
    private final String apiKey;

    public RealLlmClient(ChatClient.Builder chatClientBuilder,
                         @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClientBuilder = chatClientBuilder;
        this.apiKey = apiKey;
    }

    @Override
    public String generate(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "OPENAI_API_KEY_MISSING",
                    "Real AI mode requires OPENAI_API_KEY.");
        }
        try {
            String response = chatClientBuilder.build().prompt(prompt).call().content();
            if (response == null || response.isBlank()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "INVALID_AI_RESPONSE",
                        "The LLM returned an empty response.");
            }
            return response;
        } catch (ApiException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "LLM_PROVIDER_UNAVAILABLE",
                    "The configured LLM provider is unavailable.");
        }
    }
}
