#!/usr/bin/env sh
set -e
cd "$(dirname "$0")/.."
(cd discovery-server && mvn spring-boot:run) &
(cd student-service && mvn spring-boot:run) &
(cd course-service && mvn spring-boot:run) &
(cd enrollment-service && mvn spring-boot:run) &
(cd api-gateway && mvn spring-boot:run) &
wait
