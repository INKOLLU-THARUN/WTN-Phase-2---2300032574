# Student API Documentation

> This endpoint contract is assumed because no Spring Boot source or running API was available in the workspace.

## Base URL

```text
http://localhost:8080
```

Configure the base URL in `student-angular-app/src/app/app.config.ts` through `API_BASE_URL`.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/students` | List students |
| GET | `/api/students/{id}` | Get one student |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student |

## Student request body

```json
{
  "studentName": "Aarav Sharma",
  "email": "aarav@example.com",
  "phone": "9876543210",
  "department": "Computer Science",
  "course": "B.Tech CSE",
  "year": 3,
  "admissionDate": "2023-08-14",
  "status": "Active"
}
```

## Response examples

Student list:

```json
[
  {
    "studentId": 1001,
    "studentName": "Aarav Sharma",
    "email": "aarav@example.com",
    "phone": "9876543210",
    "department": "Computer Science",
    "course": "B.Tech CSE",
    "year": 3,
    "admissionDate": "2023-08-14",
    "status": "Active"
  }
]
```

Spring Boot implementations may instead return `{ "content": [...] }`; `StudentService` accepts both formats.

## Status codes

- `200 OK` - successful GET or update
- `201 Created` - student created
- `204 No Content` - successful delete
- `400 Bad Request` - validation failure
- `404 Not Found` - student ID does not exist
- `500 Internal Server Error` - backend failure
- `0` - Angular network status when the backend is unreachable

## Error response structure

```json
{
  "timestamp": "2026-12-29T21:05:51",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/students"
}
```

## CORS

Allow `http://localhost:4200` in the Spring Boot CORS configuration, for example:

```java
@CrossOrigin(origins = "http://localhost:4200")
```

For multiple environments, configure CORS in Spring Security or `WebMvcConfigurer`.

## Angular configuration

`provideHttpClient()` is registered in `app.config.ts`. `StudentService` uses the injectable API base URL and sends JSON requests.

Set:

```text
DEMO_MODE = true   // browser demonstration data
DEMO_MODE = false  // Spring Boot REST API
```

No credentials or secrets are stored in the Angular project.
