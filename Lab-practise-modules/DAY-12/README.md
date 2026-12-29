# Day 12: Kafka Event-Driven Spring Microservices

This workspace contains a Student Management System built with five Spring applications: Eureka, API Gateway, Student Service, Course Service, and Enrollment Service.

## Architecture

See [Architecture](docs/ARCHITECTURE.md) and [Kafka concepts](docs/KAFKA_CONCEPTS.md).

```text
Client -> API Gateway (8080)
       -> Student Service (8081)
       -> Course Service (8082)
       -> Enrollment Service (8083)
Enrollment Service -> Kafka (9092) -> Course Service
All applications -> Eureka (8761)
```

## Technology

- Java 17 source target (the current machine uses JDK 21)
- Spring Boot 3.4.5
- Spring Cloud 2024.0.1
- Eureka, Gateway, H2, JPA, Kafka
- Maven, JUnit 5, Mockito
- Docker Compose with Confluent Kafka 7.7.1 in KRaft mode

## Prerequisites

- JDK 17 (JDK 21 is also usable because Maven is configured with `release 17`)
- Maven 3.9+
- Docker Desktop or Docker Engine with Compose
- Postman or `curl`

## Project Structure

```text
day-12/
  discovery-server/
  api-gateway/
  student-service/
  course-service/
  enrollment-service/
  docker-compose.yml
  postman/
  screenshots/
  docs/
  scripts/
```

## Start Kafka

Windows:

```bat
scripts\start-kafka.bat
docker compose ps
```

Linux/macOS:

```sh
chmod +x scripts/*.sh
./scripts/start-kafka.sh
docker compose ps
```

Kafka UI is at `http://localhost:8090`. Kafka listens on `localhost:9092`. Topics are created by `kafka-init`.

Verify topics:

```bat
docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list
docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic enrollment-created
docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic enrollment-created-dlt
```

Stop Kafka:

```bat
scripts\stop-kafka.bat
```

Linux/macOS: `./scripts/stop-kafka.sh`.

## Start Applications

Use the following order:

1. Start Docker/Kafka.
2. Start Eureka.
3. Start Student and Course services.
4. Start Enrollment and API Gateway.

Windows script:

```bat
scripts\start-services.bat
```

Linux/macOS script:

```sh
./scripts/start-services.sh
```

Manual commands:

```bat
cd discovery-server && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd enrollment-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

Open:

- Eureka: `http://localhost:8761`
- Gateway health: `http://localhost:8080/actuator/health`
- H2 consoles: service ports `/h2-console`
- Kafka UI: `http://localhost:8090`

## API Examples

Create a student through Gateway:

```sh
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" -d "{\"name\":\"Asha Kumar\",\"email\":\"asha@example.com\",\"department\":\"CSE\",\"age\":21}"
```

Create a course:

```sh
curl -X POST http://localhost:8080/courses -H "Content-Type: application/json" -d "{\"courseName\":\"Advanced Java\",\"description\":\"Spring Boot and Kafka\",\"duration\":40,\"instructor\":\"Dr. Rao\"}"
```

Create an enrollment:

```sh
curl -X POST http://localhost:8080/enrollments -H "Content-Type: application/json" -d "{\"studentId\":1,\"courseId\":1}"
```

Invalid enrollment example:

```sh
curl -X POST http://localhost:8080/enrollments -H "Content-Type: application/json" -d "{\"studentId\":999,\"courseId\":999}"
```

Import `postman/Day-12-Kafka-Event-Driven-Microservices.postman_collection.json`.

## Verifying Kafka Events

After a successful enrollment:

1. Enrollment Service logs `Published enrollment eventId=...`.
2. Course Service logs `Received EnrollmentCreatedEvent` and `Enrollment event processed successfully`.
3. Inspect `enrollment-created` in Kafka UI at `http://localhost:8090`.

To consume directly:

```bat
docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enrollment-created --from-beginning
```

To demonstrate the dead-letter path, publish malformed JSON:

```bat
docker compose exec kafka bash -c "printf '{bad-json\n' | kafka-console-producer --bootstrap-server localhost:9092 --topic enrollment-created"
docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enrollment-created-dlt --from-beginning
```

The consumer retries processing, logs each retry, and then publishes the record to `enrollment-created-dlt`.

## Automated Tests

Run tests in each application:

```bat
cd discovery-server && mvn test
cd api-gateway && mvn test
cd student-service && mvn test
cd course-service && mvn test
cd enrollment-service && mvn test
```

Unit tests cover Student and Course CRUD, Enrollment validation and CRUD dependencies, producer invocation, and consumer processing/invalid event handling.

## Actual Validation Status

- Discovery Server: Maven build/test succeeded.
- API Gateway: Maven build/test succeeded.
- Student Service: 2 tests passed.
- Course Service: 2 tests passed.
- Enrollment Service: 3 tests passed.
- All five applications compile; only infrastructure-dependent runtime validation remains.
- Docker: Docker Desktop was present but the sandbox denied access to its engine and Docker config, so Kafka/Eureka/runtime integration could not be started here.
- Screenshots: not captured; see `screenshots/SCREENSHOTS_NOT_CAPTURED.md`.

## Troubleshooting

- If Eureka cannot find a service, confirm both registered instances and the Eureka dashboard.
- If a load-balanced call fails, confirm the target application's Eureka registration.
- If Docker is denied, start Docker Desktop outside the sandbox or grant this session access to the Docker socket/config.
- If Kafka has no leader, wait for the broker health check and rerun topic verification.
- If a consumer repeats a bad record, inspect `enrollment-created-dlt` and correct the deserialization or event data.
