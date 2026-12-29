# Inter-Service Communication Flow

## Synchronous vs. Asynchronous Communication
- **Synchronous (REST / HTTP)**: Client waits for an immediate response (e.g., Enrollment Service verifying student and course existence). Simple to reason about, requires timeouts and circuit breakers.
- **Asynchronous (Messaging / Events)**: Service publishes an event (e.g., `StudentEnrolledEvent`) to a broker so downstream services react without blocking the caller.

## Request Flow via API Gateway
1. Client sends `POST /api/enrollments` to the **API Gateway**.
2. Gateway looks up `enrollment-service` via **Service Discovery**.
3. Gateway routes the request using **load balancing** to a healthy instance.
4. **Enrollment Service** calls **Student Service** (`GET /students/{id}`) and **Course Service** (`GET /courses/{id}`) to validate IDs.
5. Enrollment Service persists the record in `enrollment_db` and returns `201 Created`.

## Resilience & Load Balancing
- **Client-side / Gateway Load Balancing** distributes traffic evenly across multiple instances.
- **Fault Tolerance**: Timeouts, retries, circuit breakers, and graceful fallbacks prevent cascading failures.
