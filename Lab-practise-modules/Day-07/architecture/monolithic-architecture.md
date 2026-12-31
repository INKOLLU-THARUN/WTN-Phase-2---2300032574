# Monolithic Architecture

## Overview
In a **monolithic architecture**, all application layers—presentation/REST controllers, business services, data access repositories, and domain entities—are packaged and deployed as a **single artifact** (for example, one Spring Boot JAR) backed by one shared database.

## Characteristics in the Student Management Baseline
- Single Maven module: `student-management-monolith`
- Single Spring Boot runtime on port `8080`
- Shared H2 database (`studentdb`)
- Direct in-process Java method calls between `StudentController`, `StudentService`, and `StudentRepository`

## Strengths
- Simple local development, debugging, and testing
- Single deployment pipeline
- Strong ACID transactions within one database

## Limitations at Scale
- Scaling one module (e.g., Enrollment) forces scaling the entire application
- Tight coupling increases deployment risk
- Shared database creates schema contention across teams
- Single point of failure for the entire system

## Advantages
- Fastest option for a small team and a new domain
- Simple transactions, debugging, deployment, and end-to-end testing
- Low infrastructure and operational cost

## Disadvantages
- A change can require a full application build and deployment
- The entire runtime must scale when only one feature is busy
- An unhandled failure or resource leak can affect every feature
- A shared schema makes independent team evolution more difficult
