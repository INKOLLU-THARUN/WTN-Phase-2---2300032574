# Service Design — Student Management System

## Core Business Services
1. **Student Service (`student-service`, port 8081)**
   - Register, update, retrieve, and delete student records.
   - Owns `students` table in `student_db`.
2. **Course Service (`course-service`, port 8082)**
   - Create, update, retrieve, and delete courses.
   - Owns `courses` table in `course_db`.
3. **Enrollment Service (`enrollment-service`, port 8083)**
   - Enroll students into courses, retrieve enrollment details, and track enrollment status (`ENROLLED`, `COMPLETED`, `DROPPED`).
   - Owns `enrollments` table in `enrollment_db`.

## Supporting Infrastructure Components
4. **API Gateway (`api-gateway`, port 8080)**
   - Single client entry point, request routing, cross-cutting concerns (CORS, rate limiting, logging, auth).
5. **Service Discovery (`service-discovery`, port 8761)**
   - Maintains live registry of service instances so services locate one another dynamically without hard-coded URLs.
