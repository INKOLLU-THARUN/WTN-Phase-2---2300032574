# Architecture

Eureka Discovery Server registers all applications. Spring Cloud Gateway forwards `/students`, `/courses`, `/enrollments`, and `/ai` to Eureka service names.

The AI service retrieves student and course data through load-balanced WebClient calls. The OpenAI provider is isolated behind an `LlmClient` interface so mock mode and tests require no external credentials.
