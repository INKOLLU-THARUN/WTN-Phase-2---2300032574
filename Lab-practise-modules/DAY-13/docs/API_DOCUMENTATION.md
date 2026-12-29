# API Documentation

All endpoints below are available directly or through the API gateway at port `8080`.

## Student

- `POST /students`
- `GET /students`
- `GET /students/{id}`
- `PUT /students/{id}`
- `DELETE /students/{id}`

## Course

- `POST /courses`
- `GET /courses`
- `GET /courses/{id}`
- `PUT /courses/{id}`
- `DELETE /courses/{id}`

## Enrollment

- `POST /enrollments`
- `GET /enrollments`
- `GET /enrollments/{id}`
- `DELETE /enrollments/{id}`

## AI

- `POST /ai/student-summary`
- `POST /ai/course-recommendation`
- `POST /ai/learning-roadmap`
- `POST /ai/performance-feedback`
- `POST /ai/course-description`

Validation failures use HTTP `400` and code `VALIDATION_ERROR`. Missing resources use `404`; downstream outages use `503`; LLM provider failures use `502`.
