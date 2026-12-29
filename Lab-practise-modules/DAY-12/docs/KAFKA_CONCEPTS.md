# Kafka Concepts

- **Broker:** A Kafka server that stores topic partitions and serves producers and consumers.
- **Topic:** A named append-only event stream. This project uses `enrollment-created` and `enrollment-created-dlt`.
- **Producer:** Enrollment Service serializes a successful enrollment event and sends it to Kafka.
- **Consumer:** Course Service receives enrollment events asynchronously.
- **Consumer Group:** `course-service-group` is shared by Course Service consumers. Kafka distributes partitions among group members and tracks committed offsets.
- **Partitions:** Ordered logs within a topic. The compose configuration creates three partitions for each topic.
- **Offsets:** Positions in a partition; offsets identify processed records and allow restart from a committed position.
- **Serialization:** JSON is used for event values. Kafka keys are strings; producer values use `JsonSerializer` and consumer values use `ErrorHandlingDeserializer` with `JsonDeserializer`.
- **Asynchronous messaging:** Enrollment creation does not call Course Service directly; it saves locally, publishes an event, and returns.
- **Retry:** Course Service uses a `DefaultErrorHandler` with a 1-second fixed backoff and two retries.
- **Dead-letter topic:** Records that remain invalid or fail processing are sent to `enrollment-created-dlt` with Kafka's dead-letter publishing recoverer.
- **Idempotency:** Course Service tracks event IDs in a process-local concurrent set to ignore duplicates. Production use should persist event IDs in a database or transactional inbox.

Failed events are not silently discarded. Inspect retries in Course Service logs and failed records in Kafka UI or with `kafka-console-consumer`.
