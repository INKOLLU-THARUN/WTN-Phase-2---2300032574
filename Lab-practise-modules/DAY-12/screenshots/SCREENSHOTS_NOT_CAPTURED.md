# Screenshots Not Captured

Actual screenshots could not be captured because Docker Desktop access and a running desktop browser session were unavailable in the sandbox. No mock or fabricated images have been added.

Capture the following manually after starting the project:

1. Docker Desktop or `docker compose ps` showing Kafka and Kafka UI running.
2. Open `http://localhost:8090` and capture the `enrollment-created` and `enrollment-created-dlt` topics.
3. Open `http://localhost:8761` and capture registered API-Gateway, STUDENT-SERVICE, COURSE-SERVICE, and ENROLLMENT-SERVICE applications.
4. Use `/actuator/health` for ports 8080, 8081, 8082, and 8083.
5. Import the Postman collection and capture successful student, course, and enrollment requests.
6. Capture Enrollment Service logs containing `Published enrollment eventId`.
7. Capture Course Service logs containing `Received EnrollmentCreatedEvent` and `Enrollment event processed successfully`.
8. Open Kafka UI and capture the enrollment event under `enrollment-created`.
9. For a failed event, publish malformed JSON with the console producer or Kafka UI, then capture the retry/DLT log and the record under `enrollment-created-dlt`.

Console DLT verification:
`docker compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enrollment-created-dlt --from-beginning`
