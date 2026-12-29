# Day 14 Completion Report

## 1. Starting state
The authorized workspace was empty. Access to adjacent folders was restricted, so no Day-13 code was reused.

## 2. Implemented
A six-module Maven microservices project was created, with a rule-based AI evaluation module, deterministic mock generation, prompt testing/comparison, a 16-case JSON dataset, runner, performance metrics, in-memory history, Actuator, gateway routes, and documentation.

## 3. Files
Major additions include the Maven reactor POM, six module POMs, AI evaluation Java classes, dataset JSON, tests, Postman collection, README, and documentation files.

## 4. APIs
The AI controller implements `/ai/evaluate`, prompt test/compare, dataset runner, performance, history, and mock `/ai/generate`.

## 5. Scoring
Scores use 0-100 relevance, completeness, clarity, factual-consistency reference overlap, and instruction adherence. Overall is the arithmetic mean. The implementation explicitly identifies rule-based and not genuinely factual.

## 6. Test results
The final AI test suite ran 5 tests with 0 failures. The tests cover evaluation scoring, empty responses, history, dataset loading, and prompt comparison.

## 7. Maven results
`mvn clean package` completed with `BUILD SUCCESS` for all reactor modules.

## 8. Eureka and gateway
Eureka, gateway route definitions, and service ports were implemented and packaged. Runtime Eureka registration was not independently verified.

## 9. Mock mode
Mock generation and rule-based evaluation require no credentials.

## 10. Real provider
No real-provider credentials were available; provider fields are not represented as successful usage.

## 11. Screenshots
See `screenshots/SCREENSHOTS_NOT_CAPTURED.md`.

## 12. Commands
```powershell
mvn clean test
mvn clean package
java -jar discovery-server\target\discovery-server-1.0.0.jar
java -jar api-gateway\target\api-gateway-1.0.0.jar
java -jar ai-service\target\ai-service-1.0.0.jar
```
