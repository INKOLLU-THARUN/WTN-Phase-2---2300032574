package com.example.day13.ai.llm;

import com.example.day13.ai.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class RealLlmClientTest {
    @Test
    void missingApiKeyReturnsClearConfigurationError() {
        RealLlmClient client = new RealLlmClient(mock(ChatClient.Builder.class), "");

        assertThatThrownBy(() -> client.generate("test"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("OPENAI_API_KEY");
    }
}
