#!/usr/bin/env sh
set -e
curl -fsS http://localhost:8761/actuator/health
curl -fsS http://localhost:8080/actuator/health
curl -fsS http://localhost:8081/actuator/health
curl -fsS http://localhost:8082/actuator/health
curl -fsS http://localhost:8083/actuator/health
