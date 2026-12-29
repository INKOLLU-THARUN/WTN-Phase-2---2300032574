# Screenshots Not Captured in Sandbox

No JDK, Maven, Postman desktop client, or GUI browser is available in this execution sandbox, so actual runtime PNG screenshots were **not** fabricated.

Capture these 13 screenshots locally after starting all three services:
1. `01-student-service-started.png` — Console log for `student-service` on port `8081`
2. `02-course-service-started.png` — Console log for `course-service` on port `8082`
3. `03-enrollment-service-started.png` — Console log for `enrollment-service` on port `8083`
4. `04-student-created.png` — Postman `POST http://localhost:8081/students` (`201 Created`)
5. `05-student-list.png` — Postman `GET http://localhost:8081/students` (`200 OK`)
6. `06-course-created.png` — Postman `POST http://localhost:8082/courses` (`201 Created`)
7. `07-course-list.png` — Postman `GET http://localhost:8082/courses` (`200 OK`)
8. `08-enrollment-created.png` — Postman `POST http://localhost:8083/enrollments` (`201 Created`)
9. `09-enrollment-list.png` — Postman `GET http://localhost:8083/enrollments` (`200 OK`)
10. `10-service-communication-success.png` — Enrollment creation showing validated student & course IDs
11. `11-student-validation-error.png` — Postman `POST /students` invalid payload (`400 Bad Request`)
12. `12-course-not-found-error.png` — Postman `GET /courses/99999` (`404 Not Found`)
13. `13-all-services-running.png` — Three terminals/windows showing 8081, 8082, and 8083 active simultaneously
