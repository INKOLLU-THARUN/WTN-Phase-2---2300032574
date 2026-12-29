# Day 5: Testing and Mocking — Student Management System

## Project Overview
This Maven project implements Day 5 of the 25-day Student Management System series, focusing on unit testing with JUnit 5 and Mockito, exception handling, and full-stack integration testing with `@SpringBootTest`, `@AutoConfigureMockMvc`, and H2.

## Technologies Used
- Java 17
- Spring Boot 3.4.5
- Maven
- Spring Web, Spring Data JPA, Spring Validation
- H2 In-Memory Database
- JUnit 5, Mockito, Spring Boot Starter Test

## Project Folder Structure
```text
Day-05-Testing-Mocking/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/studentmanagement/
    │   │   ├── StudentManagementApplication.java
    │   │   ├── controller/StudentController.java
    │   │   ├── entity/Student.java
    │   │   ├── repository/StudentRepository.java
    │   │   ├── service/StudentService.java
    │   │   ├── exception/StudentNotFoundException.java
    │   │   ├── exception/DuplicateStudentException.java
    │   │   ├── exception/GlobalExceptionHandler.java
    │   │   └── dto/ApiError.java
    │   └── resources/application.properties
    └── test/
        └── java/com/example/studentmanagement/
            ├── service/StudentServiceTest.java
            └── controller/StudentControllerIntegrationTest.java
```

## Importing into IDEs
- **IntelliJ IDEA**: `File -> Open` -> select `Day-05-Testing-Mocking/pom.xml` -> `Open as Project`.
- **Eclipse / STS**: `File -> Import -> Maven -> Existing Maven Projects` -> select `Day-05-Testing-Mocking`.

## Running the Application and Tests
```bash
mvn spring-boot:run
mvn test
```

## REST API Endpoints
- `GET /students` — 200 OK
- `GET /students/{id}` — 200 OK / 404 Not Found
- `POST /students` — 201 Created / 400 Bad Request / 409 Conflict
- `PUT /students/{id}` — 200 OK / 404 Not Found / 409 Conflict
- `DELETE /students/{id}` — 204 No Content / 404 Not Found

## Sample Request JSON
```json
{
  "studentName": "Karthik Iyer",
  "department": "Mechanical",
  "email": "karthik@example.com",
  "marks": 84.5
}
```

## Key Testing Concepts
- `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks` isolate `StudentService` from the database.
- `when().thenReturn()` stubs repository responses; `verify()` and `never()` assert interactions.
- `@SpringBootTest` + `@AutoConfigureMockMvc` boots the Spring context and exercises controllers end-to-end against H2.
- Unit tests verify isolated logic fast; integration tests verify serialization, validation, routing, and persistence.

## Expected Outputs & Checklist
- [x] 7 unit tests in `StudentServiceTest` passing
- [x] 8 integration tests in `StudentControllerIntegrationTest` passing
- [x] Exception handling verified for 400, 404, and 409
