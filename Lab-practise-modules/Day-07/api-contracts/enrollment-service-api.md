# Enrollment Service API Contract

Base Path: `/enrollments`

## Endpoints
| Method | Path | Description | Status Codes |
|---|---|---|---|
| GET | `/enrollments` | Get all enrollments | `200 OK` |
| GET | `/enrollments/{id}` | Get enrollment by ID | `200 OK`, `404 Not Found` |
| GET | `/enrollments/student/{studentId}` | Get enrollments for a student | `200 OK` |
| POST | `/enrollments` | Enroll student into a course | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| PATCH | `/enrollments/{id}/status` | Update enrollment status | `200 OK`, `404 Not Found` |

### Sample Request (`POST /enrollments`)
```json
{
  "studentId": 1,
  "courseId": 10
}
```

### Sample Response (`201 Created`)
```json
{
  "id": 100,
  "studentId": 1,
  "courseId": 10,
  "status": "ENROLLED",
  "enrolledAt": "2026-12-27T19:18:00"
}
```

### Sample Error (`404 Not Found`)
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Student or Course not found",
  "timestamp": "2026-12-27T19:18:00",
  "details": []
}
```
