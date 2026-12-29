package com.agrimarket.notification.service;

import com.agrimarket.common.security.InternalServiceAuthFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Resolves a recipient's preferredLanguage from user-service using internal-service authentication.
 * Fails safely to "en" so Kafka consumers never crash or block on lookup failures.
 */
@Slf4j
@Component
public class UserLanguageLookupClient {

    private final RestClient.Builder restClientBuilder;
    private final String internalServiceToken;

    public UserLanguageLookupClient(
            RestClient.Builder restClientBuilder,
            @Value("${internal.service-token:agri-internal-dev-token-change-in-prod}") String internalServiceToken) {
        this.restClientBuilder = restClientBuilder;
        this.internalServiceToken = internalServiceToken;
    }

    @SuppressWarnings("unchecked")
    public String resolvePreferredLanguage(Long userId) {
        if (userId == null) {
            return "en";
        }
        try {
            Map<String, Object> wrapper = restClientBuilder.build()
                    .get()
                    .uri("http://user-service/api/users/internal/{userId}/language", userId)
                    .header(InternalServiceAuthFilter.HEADER_NAME, internalServiceToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (wrapper != null && wrapper.get("data") instanceof Map<?, ?> data) {
                Object langObj = data.get("preferredLanguage");
                if (langObj instanceof String lang && !lang.isBlank()) {
                    return lang.trim();
                }
            }
        } catch (Exception ex) {
            log.warn("Could not resolve preferredLanguage for userId={}, defaulting to 'en': {}",
                    userId, ex.getClass().getSimpleName());
        }
        return "en";
    }
}
