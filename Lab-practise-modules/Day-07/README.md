# Day 7: Introduction to Microservices Architecture — Student Management System

## 1. Project Overview
This project covers Day 7 of the 25-day Student Management System plan. It transitions from the monolithic foundation (Days 1–6) into **microservices architecture design** with comprehensive architecture documentation, Mermaid diagrams, REST API contracts for future services, and a runnable baseline Spring Boot monolith.

## 2. Day 7 Learning Objectives
- Contrast Monolithic vs. Microservices architecture.
- Design loosely coupled services (`student-service`, `course-service`, `enrollment-service`).
- Understand database per service, API Gateway, Service Discovery, load balancing, and fault tolerance.
- Define clean REST API contracts before splitting codebases.

## 3. Technologies Used
- Java 17, Spring Boot 3.4.5, Maven
- Spring Web, Spring Data JPA, Spring Validation, H2 Database
- Springdoc OpenAPI (`2.8.6`)
- Markdown & Mermaid Diagrams

## 4. Complete Folder Structure
```text
Day-07-Microservices-Architecture/
├── README.md
├── pom.xml
├── architecture/
│   ├── monolithic-architecture.md
│   ├── microservices-architecture.md
│   ├── service-design.md
│   ├── database-design.md
│   ├── communication-flow.md
│   ├── architecture-decisions.md
│   └── diagrams/
│       ├── monolithic-architecture.mmd
│       ├── microservices-architecture.mmd
│       └── student-management-flow.mmd
├── api-contracts/
│   ├── student-service-api.md
│   ├── course-service-api.md
│   └── enrollment-service-api.md
└── student-management-monolith/
    ├── pom.xml
    └── src/
        ├── main/java/com/example/studentmanagement/...
        ├── main/resources/application.properties
        └── test/java/com/example/studentmanagement/StudentManagementApplicationTests.java
```

## 5. Importing & Running the Monolithic Baseline
- **IntelliJ IDEA**: `File -> Open` -> select `Day-07-Microservices-Architecture/pom.xml`.
- **Eclipse / STS**: `File -> Import -> Maven -> Existing Maven Projects`.
```bash
cd student-management-monolith
mvn spring-boot:run
mvn test
```

## 6. Testing APIs with Postman
- `GET http://localhost:8080/students`
- `GET http://localhost:8080/students/1`
- `POST http://localhost:8080/students`
- `PUT http://localhost:8080/students/1`
- `DELETE http://localhost:8080/students/1`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## 7. Day 7 Completion Checklist
- [x] Baseline monolith runs cleanly with H2 and validation
- [x] Monolithic vs. Microservices documentation completed
- [x] Mermaid diagrams created for monolith, microservices, and enrollment sequence flow
- [x] API contracts defined for Student, Course, and Enrollment services

## 8. Preparation for Day 8
- Review `architecture/service-design.md` and `api-contracts/`
- Prepare to extract `student-service` and `course-service` into independent Spring Boot projects
