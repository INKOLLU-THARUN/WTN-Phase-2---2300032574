package com.example.enrollmentservice;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest(properties = {"eureka.client.enabled=false"})
class EnrollmentServiceApplicationTests { @Test void contextLoads() {} }
