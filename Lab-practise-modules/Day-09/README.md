# Day 9: Service Discovery using Netflix Eureka

Uses Spring Boot `3.4.5` + Spring Cloud `2024.0.2` (Moorgate) BOM.

## Start Order
1. `cd discovery-server && mvn spring-boot:run` (`http://localhost:8761`)
2. `cd student-service && mvn spring-boot:run` (`:8081`)
3. `cd course-service && mvn spring-boot:run` (`:8082`)
4. `cd enrollment-service && mvn spring-boot:run` (`:8083`)

## Dynamic Lookup
`ENROLLMENT-SERVICE` uses `@LoadBalanced RestTemplate` with `http://STUDENT-SERVICE/students/{id}` and `http://COURSE-SERVICE/courses/{id}`.
