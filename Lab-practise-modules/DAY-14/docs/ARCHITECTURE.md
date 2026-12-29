# Day 14 Architecture

```mermaid
flowchart LR
  Client --> Gateway[API Gateway :8080]
  Gateway --> Eureka[Eureka :8761]
  Gateway --> Students[Student :8081]
  Gateway --> Courses[Course :8082]
  Gateway --> Enrollments[Enrollment :8083]
  Gateway --> AI[AI Evaluation :8084]
  AI --> Dataset[Evaluation Dataset]
  AI --> Metrics[Deterministic Metrics]
  AI --> History[In-memory History]
```

Evaluation history is in memory for this implementation. It avoids adding a misleading persistent schema when the original workspace had no database architecture. Restarting the AI service clears history.
