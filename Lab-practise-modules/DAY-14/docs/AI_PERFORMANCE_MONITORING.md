# AI Performance Monitoring

The performance endpoint reports process timing, successful/failed requests, and timeout count. Provider latency and provider usage are unknown when no provider is configured. Token usage and cost are explicitly returned as `UNKNOWN`, never estimated or invented.

Spring Boot Actuator exposes health, info, metrics, and Prometheus endpoints. Micrometer is included through the Spring Boot Actuator starter. Prompts and private student data should not be placed in application logs.
