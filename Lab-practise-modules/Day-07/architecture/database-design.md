# Database Design — Database per Service

## Principle
Each microservice owns its private database schema. No service queries another service's tables directly; cross-service data is accessed strictly through REST APIs or asynchronous events.

## Schemas
### Student Service (`student_db`)
- Table: `students`
  - `id` (PK, BIGINT)
  - `student_name` (VARCHAR, NOT NULL)
  - `department` (VARCHAR, NOT NULL)
  - `email` (VARCHAR, UNIQUE, NOT NULL)
  - `marks` (DOUBLE, NOT NULL)

### Course Service (`course_db`)
- Table: `courses`
  - `id` (PK, BIGINT)
  - `course_code` (VARCHAR, UNIQUE, NOT NULL)
  - `course_name` (VARCHAR, NOT NULL)
  - `department` (VARCHAR, NOT NULL)
  - `credits` (INT, NOT NULL)

### Enrollment Service (`enrollment_db`)
- Table: `enrollments`
  - `id` (PK, BIGINT)
  - `student_id` (BIGINT, NOT NULL — logical reference to Student Service)
  - `course_id` (BIGINT, NOT NULL — logical reference to Course Service)
  - `status` (VARCHAR: `ENROLLED`, `COMPLETED`, `DROPPED`)
  - `enrolled_at` (TIMESTAMP)

## Monolith Versus Future Microservices
The current baseline uses one shared H2 database and one `students` table. The microservice design deliberately separates logical databases so each future service owns its schema and no service reads or writes another service's tables.

## Cross-Service References
`student_id` and `course_id` in `enrollment_db` are logical references, not foreign keys into external databases. The Enrollment Service validates them through service APIs or a message-driven reconciliation process. Distributed transactions are avoided; compensation or eventual consistency is required if cross-service operations fail.
