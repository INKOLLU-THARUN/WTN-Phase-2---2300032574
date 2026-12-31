# Day 4 — Student Management REST API

## Objective

Practice Spring Boot REST APIs, Bean Validation, custom exceptions, and centralized
exception handling with a small student CRUD service.

## Technologies

- Java 17 or newer
- Spring Boot 3.4.5, Spring Web, Spring Data JPA, and Jakarta Bean Validation
- H2 in-memory database
- Maven
- JUnit 5, Spring MockMvc, and Spring Boot Test

## Project structure

```text
src/
  main/
    java/com/example/studentmanagement/
      controller/     REST endpoints
      entity/         JPA entity and request validation
      exception/      API error model, custom exceptions, and advice
      repository/     Spring Data repository
      service/        CRUD and business validation
      StudentManagementApplication.java
    resources/application.properties
  test/java/com/example/studentmanagement/
    StudentManagementApplicationTests.java
postman/Day-04-Student-API.postman_collection.json
pom.xml
README.md
```

## Features

- Create, list, retrieve, update, and delete students.
- Validate names, departments, email addresses, and marks (0–100).
- Reject duplicate email addresses without case sensitivity.
- Return structured API errors for invalid input (400), missing students (404),
  and duplicate emails (409). Unexpected server errors are logged and returned
  as a generic 500 response.
- Run against an embedded H2 database; no external database or service is needed.
- H2 console is enabled at `/h2-console`.

## Requirements and installation

Install Java 17+ and Maven 3.6+, then open a terminal in this folder. Maven
downloads project dependencies on the first build.

## Build and tests

```powershell
mvn clean verify
```

The integration tests exercise CRUD, field validation, duplicate handling,
not-found behavior, and malformed JSON using MockMvc and the H2 database.

## Run the application

```powershell
mvn spring-boot:run
```

The service listens at `http://localhost:8080`. It is a REST API, not a
browser-based UI. The primary endpoint is `http://localhost:8080/students`.

Example request:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/students' `
  -ContentType 'application/json' `
  -Body '{"studentName":"Ananya Rao","department":"CSE","email":"ananya@example.com","marks":88}'
```

| Method | Path | Expected result |
|---|---|---|
| GET | `/students` | All students |
| GET | `/students/{id}` | Student, or 404 |
| POST | `/students` | Created student (201) |
| PUT | `/students/{id}` | Updated student, or 404 |
| DELETE | `/students/{id}` | Empty response (204), or 404 |

Import `postman/Day-04-Student-API.postman_collection.json` into Postman for
manual endpoint checks. The H2 console is at `http://localhost:8080/h2-console`;
use JDBC URL `jdbc:h2:mem:studentdb`, username `sa`, and a blank password.

## Limitations

- H2 is in-memory, so student data is cleared when the application stops.
- There is no browser UI, authentication, or external database integration.
- No genuine application screenshot is included; use Postman or an HTTP client
  to interact with this API.
