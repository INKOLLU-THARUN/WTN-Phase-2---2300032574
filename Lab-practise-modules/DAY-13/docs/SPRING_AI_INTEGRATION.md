# Spring AI Integration

The AI service uses Spring AI `1.0.0` with the OpenAI starter and Spring Boot `3.4.5`. The Spring Cloud train is `2024.0.0`.

## Modes

- `AI_MODE=mock`: uses `MockLlmClient`; no API key or network call is required.
- `AI_MODE=real`: uses `RealLlmClient` and Spring AI `ChatClient`.

Set `OPENAI_API_KEY` and optionally `OPENAI_MODEL`. The default model is `gpt-4o-mini`.

Real provider errors are not silently downgraded to mock output. Missing keys and empty provider responses return structured error responses.
