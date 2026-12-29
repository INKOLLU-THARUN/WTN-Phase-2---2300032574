# Debugging Steps

1. Reproduce each case through MockMvc or a service unit test.
2. Trace the failing controller method and service call.
3. Inspect validation annotations and DTO values.
4. Inspect repository behavior and `Optional` result.
5. Verify HTTP status and response body.
6. Add domain/handler logic.
7. Run `mvn test` and inspect Surefire reports.
