# Day 6: API Documentation using OpenAPI and Swagger — Student Management System

## 1. Project Overview
This project implements Day 6 of the 25-day Student Management System series. It integrates **Springdoc OpenAPI 2.8.6** with **Spring Boot 3.4.5** to generate interactive **Swagger UI** documentation and **OpenAPI 3** JSON specifications for all Student CRUD endpoints.

## 2. Day 6 Learning Objectives
- Understand OpenAPI 3 specification vs. Swagger UI.
- Integrate `springdoc-openapi-starter-webmvc-ui` into Spring Boot 3.4.5.
- Configure global API metadata via `OpenApiConfig`.
- Document endpoints, parameters, request/response schemas, HTTP status codes, and examples.
- Test CRUD endpoints interactively through Swagger UI.

## 3. Technologies Used
- Java 17
- Spring Boot 3.4.5
- Maven
- Spring Web, Spring Data JPA, Spring Validation
- H2 In-Memory Database
- Springdoc OpenAPI (`2.8.6`) & Swagger UI
- Spring Boot Starter Test

## 4. Complete Folder Structure
```text
Day-06-OpenAPI-Swagger/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/studentmanagement/
    │   │   ├── StudentManagementApplication.java
    │   │   ├── config/OpenApiConfig.java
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
            └── StudentManagementApplicationTests.java
```

## 5. Maven Dependency Explanation
`org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6` auto-configures OpenAPI 3 documentation generation and embeds Swagger UI for Spring Boot 3.4.x / Spring WebMVC applications.

## 6. Importing into Eclipse, IntelliJ IDEA, or STS
- **IntelliJ IDEA**: `File -> Open` -> select `Day-06-OpenAPI-Swagger/pom.xml` -> `Open as Project`.
- **Eclipse / STS**: `File -> Import -> Maven -> Existing Maven Projects` -> select `Day-06-OpenAPI-Swagger`.

## 7. Running the Application
```bash
mvn spring-boot:run
```
Run tests with:
```bash
mvn test
```

## 8. Swagger UI URL
`http://localhost:8080/swagger-ui/index.html`

## 9. OpenAPI JSON URL
`http://localhost:8080/v3/api-docs`

## 10. Testing Each API in Swagger UI
1. Open `http://localhost:8080/swagger-ui/index.html`.
2. Expand **Student Management**.
3. Click an endpoint (`POST /students`, `GET /students`, `GET /students/{id}`, `PUT /students/{id}`, `DELETE /students/{id}`).
4. Click **Try it out**, edit parameters/body, and click **Execute**.

## 11. Sample JSON Request and Response
**Request (`POST /students`):**
```json
{
  "studentName": "Karthik Iyer",
  "department": "Mechanical",
  "email": "karthik.iyer@example.com",
  "marks": 84.5
}
```
**Response (`201 Created`):**
```json
{
  "id": 1,
  "studentName": "Karthik Iyer",
  "department": "Mechanical",
  "email": "karthik.iyer@example.com",
  "marks": 84.5
}
```

## 12. Important OpenAPI Annotations
- `@Tag`: Groups endpoints in Swagger UI.
- `@Operation`: Adds summary and description for an endpoint.
- `@ApiResponses` / `@ApiResponse`: Documents HTTP status codes and payloads.
- `@Parameter`: Documents path/query parameters.
- `@Schema`: Documents model classes and fields.
- `@ExampleObject`: Provides realistic JSON request/response examples.

## 13. Difference Between Swagger and OpenAPI
- **OpenAPI** is the vendor-neutral specification describing REST APIs in JSON/YAML.
- **Swagger** is the tooling ecosystem (such as Swagger UI) that renders and lets you interact with an OpenAPI specification.

## 14. Expected Results
- Application starts on port `8080` with H2 in-memory database.
- Swagger UI displays all 5 CRUD operations with examples and error schemas.
- `/v3/api-docs` returns valid OpenAPI 3 JSON.

## 15. Day 6 Completion Checklist
- [x] `springdoc-openapi-starter-webmvc-ui` added to `pom.xml`
- [x] `OpenApiConfig` configured with metadata
- [x] All CRUD endpoints annotated with OpenAPI annotations
- [x] `Student` and `ApiError` models documented with `@Schema`
- [x] Swagger UI & OpenAPI JSON URLs configured
- [x] Application context and MockMvc tests added
