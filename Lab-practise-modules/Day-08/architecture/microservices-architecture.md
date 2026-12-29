# Day 8 Microservices Architecture

- **student-service** (`:8081`, DB `studentdb`): Owns student registration, profiles, and marks.
- **course-service** (`:8082`, DB `coursedb`): Owns course catalog, codes, duration, and fees.
- **enrollment-service** (`:8083`, DB `enrollmentdb`): Owns enrollments and validates `studentId` and `courseId` via HTTP calls without cross-database foreign keys or circular dependencies.
