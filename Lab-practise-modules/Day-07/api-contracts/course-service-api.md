# Course Service API Contract

Base Path: `/courses`

## Endpoints
| Method | Path | Description | Status Codes |
|---|---|---|---|
| GET | `/courses` | Get all courses | `200 OK` |
| GET | `/courses/{id}` | Get course by ID | `200 OK`, `404 Not Found` |
| POST | `/courses` | Create a course | `201 Created`, `400 Bad Request`, `409 Conflict` |
| PUT | `/courses/{id}` | Update a course | `200 OK`, `400 Bad Request`, `404 Not Found` |
| DELETE | `/courses/{id}` | Delete a course | `204 No Content`, `404 Not Found` |

### Sample Request (`POST /courses`)
```json
{
  "courseCode": "CS301",
  "courseName": "Distributed Systems",
  "department": "Computer Science",
  "credits": 4
}
```

### Sample Response (`201 Created`)
```json
{
  "id": 10,
  "courseCode": "CS301",
  "courseName": "Distributed Systems",
  "department": "Computer Science",
  "credits": 4
}
```

### Sample Error (`404 Not Found`)
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Course not found with id: 99",
  "timestamp": "2026-12-27T19:18:00",
  "details": []
}
```
