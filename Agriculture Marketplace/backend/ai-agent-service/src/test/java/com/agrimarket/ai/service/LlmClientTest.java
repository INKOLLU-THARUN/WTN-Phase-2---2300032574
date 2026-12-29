package com.agrimarket.ai.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class LlmClientTest {

    private static final String TEST_URL = "https://llm.example.test/v1/chat/completions";

    private LlmClient createClient(boolean enabled, String apiKey, int maxRetries, MockRestServiceServer[] serverHolder) {
        RestClient.Builder builder = RestClient.builder();
        serverHolder[0] = MockRestServiceServer.bindTo(builder).build();
        return new LlmClient(enabled, TEST_URL, apiKey, "gpt-4o-mini", maxRetries, builder.build());
    }

    @Test
    void generateCompletion_returnsContentOnSuccess() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        LlmClient client = createClient(true, "test-key", 1, holder);

        holder[0].expect(requestTo(TEST_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andRespond(withSuccess(
                        "{\"choices\":[{\"message\":{\"content\":\"Grow paddy in Kharif season.\"}}]}",
                        MediaType.APPLICATION_JSON));

        Optional<String> result = client.generateCompletion("system", "crop advice");
        assertTrue(result.isPresent());
        assertEquals("Grow paddy in Kharif season.", result.get());
        holder[0].verify();
    }

    @Test
    void generateCompletion_skipsCallWhenDisabledOrMissingApiKey() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        LlmClient disabled = createClient(false, "test-key", 1, holder);
        assertFalse(disabled.isConfigured());
        assertTrue(disabled.generateCompletion("sys", "q").isEmpty());
        holder[0].verify();

        LlmClient missingKey = createClient(true, "   ", 1, holder);
        assertFalse(missingKey.isConfigured());
        assertTrue(missingKey.generateCompletion("sys", "q").isEmpty());
        holder[0].verify();
    }

    @Test
    void generateCompletion_doesNotRetryOn4xxClientError() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        LlmClient client = createClient(true, "bad-key", 2, holder);

        holder[0].expect(times(1), requestTo(TEST_URL))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertTrue(client.generateCompletion("sys", "q").isEmpty());
        holder[0].verify();
    }

    @Test
    void generateCompletion_retriesOnceOnTransient5xxAndSucceeds() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        LlmClient client = createClient(true, "test-key", 1, holder);

        holder[0].expect(requestTo(TEST_URL)).andRespond(withServerError());
        holder[0].expect(requestTo(TEST_URL))
                .andRespond(withSuccess(
                        "{\"choices\":[{\"message\":{\"content\":\"Recovered response\"}}]}",
                        MediaType.APPLICATION_JSON));

        Optional<String> result = client.generateCompletion("sys", "q");
        assertEquals(Optional.of("Recovered response"), result);
        holder[0].verify();
    }

    @Test
    void generateCompletion_rejectsBlankAndTruncatesExcessiveContent() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        LlmClient client = createClient(true, "test-key", 0, holder);

        holder[0].expect(requestTo(TEST_URL))
                .andRespond(withSuccess("{\"choices\":[{\"message\":{\"content\":\"   \"}}]}", MediaType.APPLICATION_JSON));
        assertTrue(client.generateCompletion("sys", "q").isEmpty());

        holder[0].reset();
        String longText = "a".repeat(LlmClient.MAX_RESPONSE_LENGTH + 250);
        holder[0].expect(requestTo(TEST_URL))
                .andRespond(withSuccess("{\"choices\":[{\"message\":{\"content\":\"" + longText + "\"}}]}", MediaType.APPLICATION_JSON));
        Optional<String> truncated = client.generateCompletion("sys", "q");
        assertTrue(truncated.isPresent());
        assertEquals(LlmClient.MAX_RESPONSE_LENGTH, truncated.get().length());
        holder[0].verify();
    }
}
