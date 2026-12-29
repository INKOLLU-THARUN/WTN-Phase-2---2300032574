# Day 04 — Exception Handling and REST API Validation

## What is included
- Custom exceptions: `StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`.
- Global exception handling using `@RestControllerAdvice` and `@ExceptionHandler`.
- Request validation using `@Valid`, `@NotBlank`, `@Email`, `@Min`, `@Max` and `@NotNull`.
- Student CRUD REST endpoints backed by Spring Data JPA.
- H2 in-memory database for easy local execution.
- Postman collection with success and error test scenarios.

## Requirements
Java 17+ and Maven 3.6+.

## Run
```bash
mvn spring-boot:run
```
Base URL: `http://localhost:8080`

H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:studentdb`
- Username: `sa`
- Password: leave blank

## API endpoints
| Method | URL | Description |
|---|---|---|
| GET | `/students` | Get all students |
| GET | `/students/{id}` | Get student by ID |
| POST | `/students` | Create student |
| PUT | `/students/{id}` | Update student |
| DELETE | `/students/{id}` | Delete student |

Valid POST/PUT JSON:
```json
{
  "studentName": "Ananya Rao",
  "department": "CSE",
  "email": "ananya@example.com",
  "marks": 88
}
```

## Required Day 04 tests
1. Create a valid student: expect HTTP 201.
2. Request a missing ID, e.g. `GET /students/99999`: expect HTTP 404.
3. Create another student using an existing email: expect HTTP 409.
4. Submit empty name, invalid email or marks outside 0–100: expect HTTP 400 with field-level validation errors.
5. Test update and delete.

Import `postman/Day-04-Student-API.postman_collection.json` into Postman.

## Optional: switch to MySQL `studentdb`
This project uses H2 by default to run independently. To use the MySQL database from earlier project days, add this dependency to `pom.xml`:
```xml
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <scope>runtime</scope>
</dependency>
```
Create the database:
```sql
CREATE DATABASE studentdb;
```
Replace the H2 datasource settings in `application.properties` with:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studentdb
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
```
Do not commit real passwords to GitHub.

## Completion checklist
- [ ] Run the application.
- [ ] Test valid student creation and CRUD.
- [ ] Verify not-found exception (404).
- [ ] Verify duplicate email exception (409).
- [ ] Verify invalid marks and other validation errors (400).
- [ ] Save Postman screenshots.
- [ ] Commit this folder to GitHub.

Note: This is a self-contained Day 04 project. If you already have your Day 01–03 application, you can merge the exception, validation and advice classes into it rather than maintaining a separate copy.
