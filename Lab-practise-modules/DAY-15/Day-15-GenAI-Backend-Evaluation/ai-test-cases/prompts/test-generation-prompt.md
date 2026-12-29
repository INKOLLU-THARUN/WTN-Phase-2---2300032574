# GenAI Prompt Evidence

## Actual Prompt
"Inspect a Spring Boot Student REST API and generate comprehensive JUnit 5 and Mockito tests for valid create/get/list/update/delete/search operations plus invalid email, missing name, missing fields, malformed JSON, duplicate email, invalid ID, and not-found behavior. Include MockMvc assertions and Mockito verify calls."

## AI-Assisted Recommendation
Use `@WebMvcTest` for HTTP contract tests, `@InjectMocks` with `@Mock` for service-unit tests, `verify(...)` for repository interactions, and `assertThrows(...)` for exception behavior.

## Developer Verification
The generated implementation was compiled and executed with Maven. It covers 12 controller tests and 9 service tests.

## Outcome
Accepted: 21 tests passed in the first complete API/service run. Rejected: no test was retained that depended on guessed endpoint names or fabricated behavior.
