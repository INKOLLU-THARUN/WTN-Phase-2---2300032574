# Architecture Decision Records (ADRs)

## ADR-001: Keep Baseline Monolith Runnable on Day 7
- **Context**: Moving straight to distributed services without design causes rework.
- **Decision**: Maintain `student-management-monolith` as a runnable reference while documenting target microservices architecture, Mermaid diagrams, and API contracts.

## ADR-002: Database per Service
- **Decision**: Assign dedicated logical databases (`student_db`, `course_db`, `enrollment_db`) to prevent tight coupling at the persistence layer.

## ADR-003: API Gateway + Service Discovery
- **Decision**: Introduce an API Gateway as the single external entry point and a Service Discovery server in subsequent days so clients never couple to dynamic internal host/port addresses.
