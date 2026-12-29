# Day 10: API Gateway using Spring Cloud Gateway

Reactive Spring Cloud Gateway (`:8080`) on Spring Boot `3.4.5` + Java `17` + Spring Cloud `2024.0.2` BOM.

## Routes
- `/students/**` -> `lb://STUDENT-SERVICE`
- `/courses/**` -> `lb://COURSE-SERVICE`
- `/enrollments/**` -> `lb://ENROLLMENT-SERVICE`
