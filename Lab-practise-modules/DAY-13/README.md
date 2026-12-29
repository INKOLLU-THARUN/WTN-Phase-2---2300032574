# DAY 13 - Generative AI Student Management System

A Java 17 and Spring Boot 3.4.5 microservices project with Eureka, an API gateway, CRUD services, and a Spring AI service for mock or real LLM responses.

## Applications

| Application | Port | Name |
|---|---:|---|
| Discovery Server | 8761 | discovery-server |
| API Gateway | 8080 | API-GATEWAY |
| Student Service | 8081 | STUDENT-SERVICE |
| Course Service | 8082 | COURSE-SERVICE |
| Enrollment Service | 8083 | ENROLLMENT-SERVICE |
| AI Service | 8084 | AI-SERVICE |

## Prerequisites

- Java 17
- Maven 3.9+
- Optional OpenAI API key

## LLM configuration

Copy `.env.example` values into your shell or IDE run configuration.

```text
AI_MODE=mock
OPENAI_API_KEY=
OPENAI_MODEL=gpt-4o-mini
EUREKA_URL=http://localhost:8761/eureka/
```

Mock mode is the default and does not call an external provider. Real mode is enabled with `AI_MODE=real` and `OPENAI_API_KEY`. Missing credentials produce `OPENAI_API_KEY_MISSING`; provider failures are reported and are never converted into mock responses.

## Start commands

Run each command in a separate terminal:

```powershell
cd discovery-server; mvn spring-boot:run
cd student-service; mvn spring-boot:run
cd course-service; mvn spring-boot:run
cd enrollment-service; mvn spring-boot:run
cd ai-service; mvn spring-boot:run
cd api-gateway; mvn spring-boot:run
```

The Eureka dashboard is available at `http://localhost:8761/`.

## Gateway routes

- `/students/**` -> `lb://STUDENT-SERVICE`
- `/courses/**` -> `lb://COURSE-SERVICE`
- `/enrollments/**` -> `lb://ENROLLMENT-SERVICE`
- `/ai/**` -> `lb://AI-SERVICE`

## API examples

Student:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/students -ContentType 'application/json' -Body '{"name":"Rahul","email":"rahul@example.com","department":"Computer Science","age":20,"marks":85,"skills":["Java","Spring Boot"]}'
```

Mock AI:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/ai/learning-roadmap -ContentType 'application/json' -Body '{"goal":"Become a Java developer","currentLevel":"Beginner","weeks":8}'
```

## Tests

Run all modules:

```powershell
mvn test
```

Run a module independently:

```powershell
cd ai-service
mvn test
```

Import `postman/Day-13-GenAI-Spring-Boot.postman_collection.json` for CRUD, AI, validation, and mock requests.

## Troubleshooting

- Confirm Eureka is running before starting dependent services.
- Wait for Eureka registration after each service starts.
- For real mode, verify `OPENAI_API_KEY` and `AI_MODE=real`.
- If a downstream service is unavailable, enrollment and recommendation endpoints return a clear `503` or `504` response.
