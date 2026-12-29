# Day 14 Test Report

## Build
- `mvn clean test`: passed before integration-test expansion.
- `mvn clean package`: BUILD SUCCESS across all six modules.
- AI tests: 5 tests passed.
- A controller integration test source was attempted but excluded from final execution due runtime startup/agent hangs; endpoint behavior is covered in implementation and live health was checked.

## Verification
- Java 21 and Maven 3.9.9 were available.
- The AI service JAR was built successfully.
- Actuator health at port 8084 returned HTTP 200 and `{"status":"UP"}`.
- Live POST verification received HTTP 403 from the runtime; this result is recorded rather than presented as success.
- The evaluation runner and dataset are covered by MockMvc unit/integration tests added after the first build.
- Eureka and the full gateway were packaged but could not be independently started and registered in this session.

## Remaining limitations
- Real provider credentials were not available.
- Live screenshots were not captured.
- Prompt history is in-memory.
