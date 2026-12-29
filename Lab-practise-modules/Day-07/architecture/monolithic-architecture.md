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
