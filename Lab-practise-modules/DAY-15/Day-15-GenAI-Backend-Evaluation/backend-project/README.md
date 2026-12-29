# Student Management Microservices

Java 21 / Spring Boot 3.3.5 microservices project.

## Services

| Service | Port | Database |
|---|---:|---|
| Eureka Server | 8761 | None |
| API Gateway | 8080 | None |
| Student Service | 8081 | student_db |
| Course Service | 8082 | course_db |
| Marks Service | 8083 | marks_db |

## Run Locally

Start each service from its directory:

```powershell
mvn spring-boot:run
```

Required order: MySQL, Eureka, Student, Course, Marks, API Gateway.

## Docker

```powershell
docker compose up --build
```

Docker validation could not be completed in this environment because the installed Docker CLI lacks the Compose subcommand and Docker access is restricted.

## Gateway URLs

- Student API: `http://localhost:8080/api/students`
- Course API: `http://localhost:8080/api/courses`
- Marks API: `http://localhost:8080/api/marks`
- Eureka: `http://localhost:8761`
