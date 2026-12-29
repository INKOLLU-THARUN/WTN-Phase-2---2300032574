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
