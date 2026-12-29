# Service Discovery Flow

`ENROLLMENT-SERVICE` uses `@LoadBalanced RestTemplate` to call `http://STUDENT-SERVICE/students/{id}` and `http://COURSE-SERVICE/courses/{id}` without hardcoded host/port URLs.
