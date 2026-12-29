package com.agrimarket.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Provider-agnostic OpenAI-compatible chat-completions client using Spring RestClient.
 * Uses explicit timeouts, bounded retries for transient errors only (5xx / timeouts),
 * strict response validation, and never logs API keys or raw prompts.
 */
@Slf4j
@Component
public class LlmClient {

    public static final int MAX_RESPONSE_LENGTH = 2000;

    private final boolean enabled;
    private final String providerUrl;
    private final String apiKey;
    private final String model;
    private final int maxRetries;
    private final RestClient restClient;

    @Autowired
    public LlmClient(
            @Value("${ai.provider.enabled:false}") boolean enabled,
            @Value("${ai.provider.url:}") String providerUrl,
            @Value("${ai.provider.api-key:}") String apiKey,
            @Value("${ai.provider.model:gpt-4o-mini}") String model,
            @Value("${ai.provider.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${ai.provider.read-timeout-ms:10000}") int readTimeoutMs,
            @Value("${ai.provider.max-retries:1}") int maxRetries) {
        this(enabled, providerUrl, apiKey, model, maxRetries, buildRestClient(connectTimeoutMs, readTimeoutMs));
    }

    LlmClient(boolean enabled, String providerUrl, String apiKey, String model, int maxRetries, RestClient restClient) {
        this.enabled = enabled;
        this.providerUrl = providerUrl == null ? "" : providerUrl.trim();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null || model.isBlank() ? "gpt-4o-mini" : model.trim();
        this.maxRetries = Math.max(0, Math.min(maxRetries, 3));
        this.restClient = restClient;
    }

    private static RestClient buildRestClient(int connectTimeoutMs, int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(Math.max(500, connectTimeoutMs)));
        factory.setReadTimeout(Duration.ofMillis(Math.max(500, readTimeoutMs)));
        return RestClient.builder().requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return enabled && !providerUrl.isBlank() && !apiKey.isBlank();
    }

    public String getModel() {
        return model;
    }

    public Optional<String> generateCompletion(String systemPrompt, String userPrompt) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.3,
                "max_tokens", 512,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        int attempts = 0;
        while (attempts <= maxRetries) {
            attempts++;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> response = restClient.post()
                        .uri(providerUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + apiKey)
                        .body(body)
                        .retrieve()
                        .body(Map.class);

                return extractAndValidateContent(response);
            } catch (HttpClientErrorException ex) {
                // Never retry 4xx auth or validation failures
                log.warn("AI provider returned non-retryable client status: {}", ex.getStatusCode().value());
                return Optional.empty();
            } catch (HttpServerErrorException | ResourceAccessException ex) {
                log.warn("AI provider transient failure (attempt {}/{}): {}", attempts, maxRetries + 1, ex.getClass().getSimpleName());
                if (attempts > maxRetries) {
                    return Optional.empty();
                }
                sleepBackoff(attempts);
            } catch (Exception ex) {
                log.warn("AI provider unexpected error: {}", ex.getClass().getSimpleName());
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    private Optional<String> extractAndValidateContent(Map<String, Object> response) {
        if (response == null) {
            return Optional.empty();
        }
        Object choicesObj = response.get("choices");
        if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) {
            return Optional.empty();
        }
        Object firstChoice = choices.get(0);
        if (!(firstChoice instanceof Map<?, ?> choiceMap)) {
            return Optional.empty();
        }
        Object messageObj = choiceMap.get("message");
        if (!(messageObj instanceof Map<?, ?> messageMap)) {
            return Optional.empty();
        }
        Object contentObj = messageMap.get("content");
        if (!(contentObj instanceof String content)) {
            return Optional.empty();
        }
        String trimmed = content.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }
        if (trimmed.length() > MAX_RESPONSE_LENGTH) {
            trimmed = trimmed.substring(0, MAX_RESPONSE_LENGTH);
        }
        return Optional.of(trimmed);
    }

    private void sleepBackoff(int attempt) {
        try {
            Thread.sleep(Math.min(1000L, 200L * attempt));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
