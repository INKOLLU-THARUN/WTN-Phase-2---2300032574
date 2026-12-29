# Architecture

## Microservices

```mermaid
flowchart LR
    Client --> Gateway[API Gateway :8080]
    Gateway -->|lb://STUDENT-SERVICE| Student[Student Service :8081]
    Gateway -->|lb://COURSE-SERVICE| Course[Course Service :8082]
    Gateway -->|lb://ENROLLMENT-SERVICE| Enrollment[Enrollment Service :8083]
    Student --> Eureka[Eureka :8761]
    Course --> Eureka
    Enrollment --> Eureka
    Gateway --> Eureka
    Enrollment -->|Kafka JSON event| Kafka[(Kafka :9092)]
    Kafka --> Course
```

## Enrollment Request Flow

```mermaid
sequenceDiagram
    participant C as Postman/Client
    participant G as API Gateway
    participant E as Enrollment Service
    participant S as Student Service
    participant R as Course Service
    participant K as Kafka
    C->>G: POST /enrollments
    G->>E: Route request
    E->>S: Eureka discovery lookup
    S-->>E: Student exists
    E->>R: Eureka discovery lookup
    R-->>E: Course exists
    E->>E: Save enrollment
    E->>K: Publish enrollment-created
    K-->>E: Publish acknowledgement
    E-->>C: 201 enrollment response
    K-->>R: Consume event asynchronously
```

## Producer-Consumer Event Flow

```mermaid
flowchart LR
    A[Enrollment saved] --> B[EnrollmentEventProducer]
    B --> C[enrollment-created topic]
    C --> D[Course Service consumer group]
    D -->|Success| E[Log processed]
    D -->|Retry 2 times| F{Recovered?}
    F -->|No| G[enrollment-created-dlt]
    F -->|Yes| E
```
