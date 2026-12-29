# Day-15: GenAI and Backend Evaluation

This laboratory workspace contains a practical standalone Spring Boot Student REST API demonstration, test suite, debugging evidence, SQL scripts, code review, and backend component audit.

## Technology

Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Bean Validation, H2, JUnit 5, Mockito, Maven, Springdoc OpenAPI.

## Structure

- `ai-test-cases/`: generated test documentation, JUnit evidence, Postman collection
- `debugging/`: exception scenarios and corrected behavior
- `sql-queries/`: MySQL-targeted and H2-verifiable SQL
- `code-review/`: original/improved StudentService evidence
- `backend-project/`: standalone demonstration
- `screenshots/`: genuine evidence location and missing screenshot instructions
- `docs/` and `reports/`: final reports

## Run Tests

```powershell
cd backend-project\student-service
mvn clean test
mvn clean package
```

## Run API

```powershell
cd backend-project\student-service
mvn spring-boot:run
```

Open `http://localhost:8081/swagger-ui/index.html` and `http://localhost:8081/h2-console`.

## SQL

Run `sql-queries/*.sql` against a disposable MySQL instance. The `SqlScriptVerificationTest` verifies schema, sample data, insert, update, join, group-by, and delete behavior against H2.

## Evidence Status

API/service tests: 21 passed. SQL verification: 1 passed. Screenshots: none captured; see `screenshots/SCREENSHOTS_NOT_CAPTURED.md`.
