# Microservices Architecture

## Overview
**Microservices architecture** structures an application as a collection of small, autonomous, loosely coupled services aligned around business capabilities. Each service owns its data, runs in its own process, communicates over APIs, and can be deployed and scaled independently.

## Monolith vs. Microservices
| Dimension | Monolithic | Microservices |
|---|---|---|
| Deployment | Single JAR/WAR | Independent per service |
| Database | Shared database | Database per service |
| Scaling | Scale entire app | Scale hot services independently |
| Coupling | Tight, in-process | Loose, over HTTP/messaging |
| Fault Isolation | One crash can impact all | Isolated with circuit breakers/timeouts |
| Complexity | Low operational overhead | Higher (discovery, gateway, tracing) |

## Why Organizations Adopt Microservices
- Faster independent release cycles across teams
- Targeted horizontal scaling for high-traffic endpoints
- Improved fault isolation and resilience
- Freedom to evolve each service's internals independently

## Loose Coupling and Service Independence
Loose coupling means that services expose stable business contracts instead of sharing classes or database schemas. In this system, the Enrollment Service sends HTTP requests to the Student and Course services rather than joining their tables. Each service can be built, tested, deployed, and scaled independently.

## Communication Styles
- **Synchronous REST communication** is used when the caller needs an immediate result, such as validating a student and course before creating an enrollment.
- **Asynchronous messaging** is used for decoupled notifications, such as publishing an enrollment-created event. The caller does not wait for downstream processing.
- REST is useful for CRUD operations and resource lookup, but distributed calls need timeouts, bounded retries, and circuit breakers.

## Runtime Infrastructure
- **Database per service**: each service owns and controls its persistence model. Direct cross-service database access is prohibited.
- **Service discovery**: services register themselves and resolve current instance locations dynamically instead of using fixed hostnames.
- **API Gateway**: provides one external entry point, routes requests, and centralizes concerns such as authentication, CORS, rate limiting, and logging.
- **Load balancing**: traffic is distributed across healthy service instances so one instance is not overloaded.
- **Fault tolerance**: timeouts, retries, circuit breakers, fallbacks, bulkheads, and health checks limit the effect of partial failures.
- **Independent deployment**: a service can be released without rebuilding or redeploying unrelated services, provided its API contract remains compatible.
- **Scalability**: only the services with high demand need additional instances.

## Practical Real-World Example
A university enrollment portal can route requests through a gateway. The Student Service verifies identity, the Course Service verifies capacity and course details, and the Enrollment Service persists the relationship. A course-catalog search may scale separately from student registration, while both continue to use independent databases.

## Key Challenges
- Distributed system complexity (network latency, partial failures)
- Data consistency across separate databases (eventual consistency)
- Observability, centralized logging, and distributed tracing
- Service discovery, API versioning, and contract testing
