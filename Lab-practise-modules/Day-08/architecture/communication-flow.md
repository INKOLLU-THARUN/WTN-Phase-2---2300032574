# Inter-Service Communication Flow

1. Client sends `POST /enrollments` to `enrollment-service` (`:8083`).
2. `StudentClient` calls `GET http://localhost:8081/students/{studentId}`.
3. `CourseClient` calls `GET http://localhost:8082/courses/{courseId}`.
4. On `404 Not Found` from either service, `EnrollmentService` throws `InvalidReferenceException` (`400 Bad Request`).
5. On timeout or connection refusal, `ServiceUnavailableException` (`503 Service Unavailable`) is returned.
