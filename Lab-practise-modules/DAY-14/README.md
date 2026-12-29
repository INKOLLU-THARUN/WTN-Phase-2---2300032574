# Day 14 - GenAI Evaluation, Testing, Quality & Monitoring

This workspace contains a Java 17 / Spring Boot microservices project for deterministic GenAI evaluation.

## Modules
- `discovery-server` - Eureka on port 8761
- `api-gateway` - Gateway on port 8080
- `student-service` - port 8081
- `course-service` - port 8082
- `enrollment-service` - port 8083
- `ai-service` - evaluation and mock generation on port 8084

## Run
```powershell
mvn clean package
java -jar discovery-server\target\discovery-server-1.0.0.jar
java -jar api-gateway\target\api-gateway-1.0.0.jar
java -jar ai-service\target\ai-service-1.0.0.jar
```

## Key APIs
- `POST /ai/evaluate`
- `POST /ai/evaluation/prompts/test`
- `POST /ai/evaluation/prompts/compare`
- `POST /ai/evaluation/run`
- `GET /ai/evaluation/performance`
- `GET /ai/evaluation/history`
- `GET /ai/evaluation/history/{id}`
- `GET /actuator/health`

Evaluation is deterministic and rule-based. It is not an LLM factuality detector. Real-provider integration can be added as an optional judge but no API key is used or stored by this implementation.
