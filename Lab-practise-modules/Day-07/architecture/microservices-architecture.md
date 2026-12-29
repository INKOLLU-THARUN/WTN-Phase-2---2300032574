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

## Key Challenges
- Distributed system complexity (network latency, partial failures)
- Data consistency across separate databases (eventual consistency)
- Observability, centralized logging, and distributed tracing
- Service discovery, API versioning, and contract testing
