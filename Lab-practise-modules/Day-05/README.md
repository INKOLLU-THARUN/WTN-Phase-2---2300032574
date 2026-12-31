# Day 5: Testing and Mocking - Student Management System

## Project objective

Build and verify a Spring Boot REST API for student management while demonstrating unit testing with JUnit 5 and Mockito, exception handling, and integration testing with MockMvc and an H2 database.

## Day-5 learning objectives

- Unit-test service behavior in isolation with `@ExtendWith(MockitoExtension.class)`.
- Mock repository dependencies with `@Mock`, `@InjectMocks`, `when()`, `verify()`, and `never()`.
- Test REST controllers end-to-end with `@SpringBootTest`, `@AutoConfigureMockMvc`, and `MockMvc`.
- Verify validation, successful responses, not-found responses, and duplicate-email conflicts.
- Test CRUD behavior against an in-memory H2 database.

## Technologies used

- Java 17
- Spring Boot 3.4.5
- Maven
- Spring Web
- Spring Data JPA
- Spring Validation
- H2 in-memory database
- JUnit 5
- Mockito
- Spring Boot Test

## Features implemented

- Create, read, update, and delete students.
- Validate student name, department, email, and marks.
- Reject duplicate email addresses, including case-only differences.
- Return consistent JSON error responses for 400, 404, and 409 cases.
- Unit-test service logic and repository interactions.
- Integration-test REST endpoints with H2 persistence.

## Project folder structure

```text
Day-05/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/example/studentmanagement/
│   │   │   ├── StudentManagementApplication.java
│   │   │   ├── controller/StudentController.java
│   │   │   ├── dto/ApiError.java
│   │   │   ├── entity/Student.java
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateStudentException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── StudentNotFoundException.java
│   │   │   ├── repository/StudentRepository.java
│   │   │   └── service/StudentService.java
│   │   └── resources/application.properties
│   └── test/
│       └── java/com/example/studentmanagement/
│           ├── controller/StudentControllerIntegrationTest.java
│           └── service/StudentServiceTest.java
└── target/
```

## Installation

Requirements:

- JDK 17 or newer
- Maven 3.8 or newer

From this folder:

```powershell
mvn clean test
```

Dependencies are managed by Maven and do not require manual installation.

## Run the application

```powershell
mvn spring-boot:run
```

The application starts at `http://localhost:8080`. The H2 database console is available at `http://localhost:8080/h2-console`.

H2 console settings:

- JDBC URL: `jdbc:h2:mem:studentdb`
- Username: `sa`
- Password: empty

## REST API endpoints

| Method | Endpoint | Success | Main error responses |
|---|---|---|---|
| GET | `/students` | 200 | - |
| GET | `/students/{id}` | 200 | 404 |
| POST | `/students` | 201 | 400, 409 |
| PUT | `/students/{id}` | 200 | 400, 404, 409 |
| DELETE | `/students/{id}` | 204 | 404 |

## Sample request

```json
{
  "studentName": "Karthik Iyer",
  "department": "Mechanical",
  "email": "karthik@example.com",
  "marks": 84.5
}
```

Example with PowerShell and `Invoke-RestMethod`:

```powershell
$body = @{
  studentName = "Karthik Iyer"
  department = "Mechanical"
  email = "karthik@example.com"
  marks = 84.5
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/students" -Method Post -ContentType "application/json" -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/students" -Method Get
```

## Testing

Run the complete suite:

```powershell
mvn test
```

Run a clean build:

```powershell
mvn clean package
```

The suite uses:

- 10 service unit tests in `StudentServiceTest`.
- 11 REST integration tests in `StudentControllerIntegrationTest`.
- `MockMvc` without a separately running server for controller integration tests.
- H2 for real JPA persistence during integration tests.

## Expected output

- Valid create returns `201 Created`.
- Valid get/update returns `200 OK`.
- Valid delete returns `204 No Content`.
- Invalid fields return `400 Bad Request` with a details array.
- Missing students return `404 Not Found`.
- Duplicate email addresses return `409 Conflict`, including emails differing only by case.

## Remaining limitations

- The H2 database is in-memory and resets whenever the application restarts.
- The project has no browser UI or authentication.
- No screenshot was created because a browser/screenshot workflow was not available in this audit environment.
- Live HTTP startup was blocked in the audit sandbox because Tomcat could not establish a loopback socket. Run `mvn spring-boot:run` outside the restricted sandbox to verify the server on port 8080.
