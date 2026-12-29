# Student Service API Contract

Base Path: `/students`

## Endpoints
| Method | Path | Description | Status Codes |
|---|---|---|---|
| GET | `/students` | Get all students | `200 OK` |
| GET | `/students/{id}` | Get student by ID | `200 OK`, `404 Not Found` |
| POST | `/students` | Register a student | `201 Created`, `400 Bad Request`, `409 Conflict` |
| PUT | `/students/{id}` | Update a student | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| DELETE | `/students/{id}` | Delete a student | `204 No Content`, `404 Not Found` |

### Sample Request (`POST /students`)
```json
{
  "studentName": "Aarav Sharma",
  "department": "Computer Science",
  "email": "aarav.sharma@example.com",
  "marks": 88.5
}
```

### Sample Response (`201 Created`)
```json
{
  "id": 1,
  "studentName": "Aarav Sharma",
  "department": "Computer Science",
  "email": "aarav.sharma@example.com",
  "marks": 88.5
}
```

### Sample Error (`404 Not Found`)
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 99",
  "timestamp": "2026-12-27T19:18:00",
  "details": []
}
```
