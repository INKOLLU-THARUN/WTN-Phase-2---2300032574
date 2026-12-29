# Backend Project Evaluation

| Component | Status | Evidence |
|---|---|---|
| Eureka Server | IMPLEMENTED | Spring Eureka server application and port 8761 configuration |
| API Gateway | IMPLEMENTED | Discovery routes for all three services |
| Student Service | IMPLEMENTED | CRUD, validation, pagination, search, H2/MySQL configuration |
| Course Service | IMPLEMENTED | CRUD, pagination, department/instructor/name search |
| Marks Service | IMPLEMENTED | CRUD, calculations, student/course lookup, result summaries |
| Feign Communication | IMPLEMENTED | Student and Course discovery clients with fallback factories |
| MySQL | CONFIGURED | Separate databases and Docker initialization |
| Docker Compose | IMPLEMENTED | All services, MySQL persistence, initialization, dependencies |
| JUnit/Mockito | PARTIAL | Tests and Surefire student evidence; course/marks run blocked by environment agent behavior |
| Docker Runtime | NOT VERIFIED | Docker Compose plugin unavailable/restricted |

Remaining runtime verification: MySQL, Eureka dashboard, gateway routing, Docker containers, and live service registration require infrastructure execution.
