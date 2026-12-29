# Architecture

```mermaid
flowchart LR
    Client[Postman / Browser] --> Gateway[API Gateway :8080]
    Gateway --> Student[Student Service :8081]
    Gateway --> Course[Course Service :8082]
    Gateway --> Marks[Marks Service :8083]
    Student --> Eureka[Eureka :8761]
    Course --> Eureka
    Marks --> Eureka
    Gateway --> Eureka
    Student --> StudentDB[(student_db)]
    Course --> CourseDB[(course_db)]
    Marks --> MarksDB[(marks_db)]
    Marks -->|Feign| Student
    Marks -->|Feign| Course
```

## Responsibilities

- Eureka provides discovery.
- Gateway provides routes and CORS.
- Student owns student data.
- Course owns course data.
- Marks owns marks and calculates results.
- Marks validates student/course references through Eureka-discovered Feign clients.
