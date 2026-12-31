# Day 08: Convert Monolith into Independent Microservices

## Objective
This lab converts the Student Management System monolith concept into three independently executable Spring Boot 3.4.5 microservices. Each service has its own REST API, Maven project, H2 database, validation rules, Swagger UI, and tests.

## Monolith vs Microservices
A monolith packages all features in one application and one deployment unit. Microservices separate features into independently built and run services. Day 08 uses independent services; they do not call or depend on one another.

The split was made into:
- **Student Service**: student records
- **Course Service**: course records
- **Marks Service**: student/course marks records

## Architecture

```mermaid
flowchart LR
    Client[API Client / Postman / Browser] --> Student[Student Service :8081]
    Client --> Course[Course Service :8082]
    Client --> Marks[Marks Service :8083]

    Student --> StudentDB[(H2 studentdb)]
    Course --> CourseDB[(H2 coursedb)]
    Marks --> MarksDB[(H2 marksdb)]
```

There is no mandatory inter-service communication in Day 08. Student and course IDs in the Marks Service are stored as independent identifiers.

## Folder Structure

```text
Day-08/
├── student-service/
├── course-service/
├── marks-service/
├── screenshots/
├── postman/
└── README.md
```

## Service Responsibilities

| Service | Port | Responsibility | Database |
|---|---:|---|---|
| student-service | 8081 | Student CRUD | `jdbc:h2:mem:studentdb` |
| course-service | 8082 | Course CRUD | `jdbc:h2:mem:coursedb` |
| marks-service | 8083 | Marks CRUD and filtering | `jdbc:h2:mem:marksdb` |

H2 data is in memory and is lost whenever the corresponding application stops.

## Technology
- Java 17
- Spring Boot 3.4.5
- Maven
- Spring Web
- Spring Data JPA
- H2
- Jakarta Validation
- Spring Boot Starter Test
- Springdoc OpenAPI / Swagger UI

## Import and Run

Open this folder in VS Code or IntelliJ. Import each service separately as a Maven project. Do not create a parent project or require other services to start.

Run each service independently:

```bash
cd student-service
mvn spring-boot:run
```

```bash
cd course-service
mvn spring-boot:run
```

```bash
cd marks-service
mvn spring-boot:run
```

All three can run simultaneously in separate terminals.

## REST Endpoints

### Student Service
| Method | URL | Success |
|---|---|---|
| POST | `/students` | 201 Created |
| GET | `/students` | 200 OK |
| GET | `/students/{id}` | 200 OK / 404 |
| PUT | `/students/{id}` | 200 OK / 404 |
| DELETE | `/students/{id}` | 204 No Content / 404 |

### Course Service
| Method | URL | Success |
|---|---|---|
| POST | `/courses` | 201 Created |
| GET | `/courses` | 200 OK |
| GET | `/courses/{id}` | 200 OK / 404 |
| PUT | `/courses/{id}` | 200 OK / 404 |
| DELETE | `/courses/{id}` | 204 No Content / 404 |

### Marks Service
| Method | URL | Success |
|---|---|---|
| POST | `/marks` | 201 Created |
| GET | `/marks` | 200 OK |
| GET | `/marks/{id}` | 200 OK / 404 |
| PUT | `/marks/{id}` | 200 OK / 404 |
| DELETE | `/marks/{id}` | 204 No Content / 404 |
| GET | `/marks/student/{studentId}` | 200 OK |
| GET | `/marks/course/{courseId}` | 200 OK |

## Postman Examples

### Create Student
`POST http://localhost:8081/students`

```json
{
  "name": "Rahul Sharma",
  "email": "rahul@gmail.com",
  "department": "Computer Science",
  "age": 21,
  "phone": "9876543210"
}
```

Other student requests:
- `GET http://localhost:8081/students`
- `GET http://localhost:8081/students/1`
- `PUT http://localhost:8081/students/1` with the same JSON shape
- `DELETE http://localhost:8081/students/1`

Duplicate email returns `409 Conflict`; missing ID returns `404 Not Found`; invalid fields return `400 Bad Request`.

### Create Course
`POST http://localhost:8082/courses`

```json
{
  "courseName": "Java Full Stack Development",
  "courseCode": "JAVA101",
  "description": "Java, Spring Boot and Angular",
  "duration": 6,
  "department": "Computer Science"
}
```

Other course requests:
- `GET http://localhost:8082/courses`
- `GET http://localhost:8082/courses/1`
- `PUT http://localhost:8082/courses/1` with the same JSON shape
- `DELETE http://localhost:8082/courses/1`

Duplicate course code returns `409 Conflict`.

### Create Marks
`POST http://localhost:8083/marks`

```json
{
  "studentId": 1,
  "courseId": 1,
  "subject": "Java Programming",
  "marksObtained": 85,
  "maximumMarks": 100
}
```

Other marks requests:
- `GET http://localhost:8083/marks`
- `GET http://localhost:8083/marks/1`
- `PUT http://localhost:8083/marks/1` with the same JSON shape
- `DELETE http://localhost:8083/marks/1`
- `GET http://localhost:8083/marks/student/1`
- `GET http://localhost:8083/marks/course/1`

Marks over the maximum return `400 Bad Request`; missing records return `404 Not Found`.

## Swagger and H2

| Service | Swagger UI | H2 Console | JDBC URL |
|---|---|---|---|
| Student | http://localhost:8081/swagger-ui/index.html | http://localhost:8081/h2-console | `jdbc:h2:mem:studentdb` |
| Course | http://localhost:8082/swagger-ui/index.html | http://localhost:8082/h2-console | `jdbc:h2:mem:coursedb` |
| Marks | http://localhost:8083/swagger-ui/index.html | http://localhost:8083/h2-console | `jdbc:h2:mem:marksdb` |

Use username `sa` and a blank password in the H2 consoles.

## Tests

Execute all tests:

```bash
cd student-service && mvn clean test
cd course-service && mvn clean test
cd marks-service && mvn clean test
```

The suites cover application context loading, service logic, validation, CRUD operations, missing IDs, duplicate values, and Marks filtering.

## Troubleshooting
- **Port already in use:** stop the process using 8081, 8082, or 8083.
- **H2 table missing:** confirm the service started and open the matching `/h2-console`.
- **Data disappeared:** H2 in-memory data is lost after application shutdown.
- **Swagger unavailable:** wait for Spring Boot startup and verify the expected port.
- **Conflict response:** duplicate email or course code already exists.
- **Bad request:** check required fields and validation constraints.

## Screenshot Checklist
Do not add fake screenshots. Capture these manually after successful startup:

1. Student Service running on port 8081.
2. Course Service running on port 8082.
3. Marks Service running on port 8083.
4. Student CRUD API tested in Postman.
5. Course CRUD API tested in Postman.
6. Marks CRUD API tested in Postman.
7. Student Swagger UI.
8. Course Swagger UI.
9. Marks Swagger UI.

Place real screenshots in [`screenshots/`](./screenshots/).

## Learning Outcomes
After this lab you should be able to explain independent Spring Boot services, isolated H2 databases, REST CRUD architecture, validation and exception handling, Swagger documentation, Maven testing, and service-level deployment.

## Preparation for Day 09
Day 09 can add service discovery, API gateways, cross-service communication, centralized configuration, resilience patterns, or containerized deployment while preserving the independent data boundaries established in Day 08.
