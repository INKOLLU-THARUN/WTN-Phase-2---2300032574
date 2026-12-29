# Day 8: Splitting Monolithic Application into Independent Microservices

## Overview
Splits the Student Management System into three independent Spring Boot 3.4.5 / Java 17 microservices:
- **student-service** (`:8081`, H2 `studentdb`, `/students`)
- **course-service** (`:8082`, H2 `coursedb`, `/courses`)
- **enrollment-service** (`:8083`, H2 `enrollmentdb`, `/enrollments`)

## Running Each Service
```bash
cd student-service && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd enrollment-service && mvn spring-boot:run
```

## Running Tests
```bash
cd student-service && mvn test
cd course-service && mvn test
cd enrollment-service && mvn test
```

## H2 Consoles
- Student DB: `http://localhost:8081/h2-console` (`jdbc:h2:mem:studentdb`)
- Course DB: `http://localhost:8082/h2-console` (`jdbc:h2:mem:coursedb`)
- Enrollment DB: `http://localhost:8083/h2-console` (`jdbc:h2:mem:enrollmentdb`)

## Completion Checklist
- [x] Three independent Spring Boot 3.4.5 microservices with isolated H2 DBs
- [x] `RestTemplate` inter-service validation with timeout & `503` handling
- [x] Unit & MockMvc tests across all three services
- [x] Valid Postman collection (`postman/Day-08-Microservices.postman_collection.json`)
- [ ] Local runtime screenshots (see `screenshots/SCREENSHOTS_NOT_CAPTURED.md`)
